package tn.esprit.achat.supplier.services;

import java.util.List;

import tn.esprit.achat.supplier.entities.Fournisseur;

public interface IFournisseurService {

    List<Fournisseur> retrieveAllFournisseurs();

    Fournisseur retrieveFournisseur(Long id);

    Fournisseur addFournisseur(Fournisseur fournisseur);

    Fournisseur updateFournisseur(Long id, Fournisseur fournisseur);

    void deleteFournisseur(Long id);

    Fournisseur assignSecteurActiviteToFournisseur(Long idSecteurActivite, Long idFournisseur);
}
