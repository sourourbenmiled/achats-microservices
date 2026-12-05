package tn.esprit.achat.invoice.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import tn.esprit.achat.invoice.entities.Facture;

public interface IFactureService {

    List<Facture> retrieveAllFactures();

    Facture retrieveFacture(Long factureId);

    Facture addFacture(Facture facture);

    void cancelFacture(Long factureId);

    List<Facture> getFacturesByFournisseur(Long idFournisseur);

    void assignOperateurToFacture(Long idOperateur, Long idFacture);

    BigDecimal pourcentageRecouvrement(LocalDate startDate, LocalDate endDate);
}
