package tn.esprit.achat.supplier.services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.achat.supplier.entities.DetailFournisseur;
import tn.esprit.achat.supplier.entities.Fournisseur;
import tn.esprit.achat.supplier.entities.SecteurActivite;
import tn.esprit.achat.supplier.exception.ResourceNotFoundException;
import tn.esprit.achat.supplier.repositories.FournisseurRepository;
import tn.esprit.achat.supplier.repositories.SecteurActiviteRepository;

@Service
@Transactional
public class FournisseurServiceImpl implements IFournisseurService {

    private final FournisseurRepository fournisseurRepository;
    private final SecteurActiviteRepository secteurActiviteRepository;

    public FournisseurServiceImpl(FournisseurRepository fournisseurRepository,
            SecteurActiviteRepository secteurActiviteRepository) {
        this.fournisseurRepository = fournisseurRepository;
        this.secteurActiviteRepository = secteurActiviteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Fournisseur> retrieveAllFournisseurs() {
        return fournisseurRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Fournisseur retrieveFournisseur(Long id) {
        return fournisseurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fournisseur introuvable : " + id));
    }

    @Override
    public Fournisseur addFournisseur(Fournisseur fournisseur) {
        fournisseur.setIdFournisseur(null);
        DetailFournisseur detail = fournisseur.getDetailFournisseur();
        if (detail == null) {
            detail = new DetailFournisseur();
        }
        detail.setIdDetailFournisseur(null);
        if (detail.getDateDebutCollaboration() == null) {
            detail.setDateDebutCollaboration(LocalDate.now());
        }
        fournisseur.setDetailFournisseur(detail);
        return fournisseurRepository.save(fournisseur);
    }

    @Override
    public Fournisseur updateFournisseur(Long id, Fournisseur fournisseur) {
        Fournisseur existing = retrieveFournisseur(id);
        existing.setCode(fournisseur.getCode());
        existing.setLibelle(fournisseur.getLibelle());
        existing.setCategorieFournisseur(fournisseur.getCategorieFournisseur());
        DetailFournisseur incoming = fournisseur.getDetailFournisseur();
        if (incoming != null) {
            DetailFournisseur detail = existing.getDetailFournisseur() != null
                    ? existing.getDetailFournisseur() : new DetailFournisseur();
            detail.setEmail(incoming.getEmail());
            detail.setAdresse(incoming.getAdresse());
            detail.setMatricule(incoming.getMatricule());
            if (incoming.getDateDebutCollaboration() != null) {
                detail.setDateDebutCollaboration(incoming.getDateDebutCollaboration());
            }
            existing.setDetailFournisseur(detail);
        }
        return fournisseurRepository.save(existing);
    }

    @Override
    public void deleteFournisseur(Long id) {
        fournisseurRepository.delete(retrieveFournisseur(id));
    }

    @Override
    public Fournisseur assignSecteurActiviteToFournisseur(Long idSecteurActivite, Long idFournisseur) {
        Fournisseur fournisseur = retrieveFournisseur(idFournisseur);
        SecteurActivite secteur = secteurActiviteRepository.findById(idSecteurActivite)
                .orElseThrow(() -> new ResourceNotFoundException("Secteur introuvable : " + idSecteurActivite));
        fournisseur.getSecteurActivites().add(secteur);
        return fournisseurRepository.save(fournisseur);
    }
}
