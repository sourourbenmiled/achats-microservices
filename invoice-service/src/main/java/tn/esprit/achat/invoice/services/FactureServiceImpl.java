package tn.esprit.achat.invoice.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;
import tn.esprit.achat.invoice.dto.ProductDto;
import tn.esprit.achat.invoice.entities.DetailFacture;
import tn.esprit.achat.invoice.entities.Facture;
import tn.esprit.achat.invoice.entities.Operateur;
import tn.esprit.achat.invoice.exception.ResourceNotFoundException;
import tn.esprit.achat.invoice.repositories.FactureRepository;
import tn.esprit.achat.invoice.repositories.OperateurRepository;

@Slf4j
@Service
@Transactional
public class FactureServiceImpl implements IFactureService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final int SCALE = 3;

    private final FactureRepository factureRepository;
    private final OperateurRepository operateurRepository;
    private final RemoteServicesGateway remote;

    public FactureServiceImpl(FactureRepository factureRepository, OperateurRepository operateurRepository,
            RemoteServicesGateway remote) {
        this.factureRepository = factureRepository;
        this.operateurRepository = operateurRepository;
        this.remote = remote;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Facture> retrieveAllFactures() {
        return factureRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Facture retrieveFacture(Long factureId) {
        return factureRepository.findById(factureId)
                .orElseThrow(() -> new ResourceNotFoundException("Facture introuvable : " + factureId));
    }

    /**
     * Création d'une facture : vérifie le fournisseur (supplier-service), récupère le prix de chaque
     * produit (product-service) puis calcule les montants et remises de chaque détail et de la facture.
     */
    @Override
    public Facture addFacture(Facture facture) {
        remote.getSupplier(facture.getIdFournisseur());

        facture.setIdFacture(null);
        facture.setArchivee(Boolean.FALSE);
        LocalDate today = LocalDate.now();
        facture.setDateCreationFacture(today);
        facture.setDateDerniereModificationFacture(today);

        Set<DetailFacture> details = facture.getDetailsFacture() == null
                ? new HashSet<>() : facture.getDetailsFacture();
        BigDecimal montantFacture = BigDecimal.ZERO;
        BigDecimal montantRemise = BigDecimal.ZERO;

        for (DetailFacture detail : details) {
            ProductDto produit = remote.getProduct(detail.getIdProduit());
            int pourcentage = detail.getPourcentageRemise() == null ? 0 : detail.getPourcentageRemise();

            BigDecimal prixTotal = produit.getPrix().multiply(BigDecimal.valueOf(detail.getQteCommandee()));
            BigDecimal remiseDetail = prixTotal.multiply(BigDecimal.valueOf(pourcentage))
                    .divide(HUNDRED, SCALE, RoundingMode.HALF_UP);
            BigDecimal totalApresRemise = prixTotal.subtract(remiseDetail).setScale(SCALE, RoundingMode.HALF_UP);

            detail.setIdDetailFacture(null);
            detail.setPourcentageRemise(pourcentage);
            detail.setMontantRemise(remiseDetail);
            detail.setPrixTotalDetail(totalApresRemise);
            detail.setFacture(facture);

            montantFacture = montantFacture.add(totalApresRemise);
            montantRemise = montantRemise.add(remiseDetail);
        }
        facture.setDetailsFacture(details);
        facture.setMontantFacture(montantFacture);
        facture.setMontantRemise(montantRemise);
        return factureRepository.save(facture);
    }

    @Override
    public void cancelFacture(Long factureId) {
        Facture facture = retrieveFacture(factureId);
        facture.setArchivee(Boolean.TRUE);
        facture.setDateDerniereModificationFacture(LocalDate.now());
        factureRepository.save(facture);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Facture> getFacturesByFournisseur(Long idFournisseur) {
        return factureRepository.findByIdFournisseur(idFournisseur);
    }

    @Override
    public void assignOperateurToFacture(Long idOperateur, Long idFacture) {
        Facture facture = retrieveFacture(idFacture);
        Operateur operateur = operateurRepository.findById(idOperateur)
                .orElseThrow(() -> new ResourceNotFoundException("Opérateur introuvable : " + idOperateur));
        facture.setOperateur(operateur);
        factureRepository.save(facture);
    }

    /**
     * Taux de recouvrement = règlements encaissés / factures émises (non annulées) sur la période.
     * Les règlements viennent du côté lecture (CQRS) de payment-service.
     */
    @Override
    @Transactional(readOnly = true)
    public BigDecimal pourcentageRecouvrement(LocalDate startDate, LocalDate endDate) {
        BigDecimal totalFactures = factureRepository.getTotalFacturesEntreDeuxDates(startDate, endDate);
        if (totalFactures == null || totalFactures.signum() == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal encaisse = remote.getRevenue(startDate, endDate);
        return encaisse.multiply(HUNDRED).divide(totalFactures, 2, RoundingMode.HALF_UP);
    }
}
