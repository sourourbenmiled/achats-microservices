package tn.esprit.achat.product.services;

import java.util.List;

import tn.esprit.achat.product.entities.CategorieProduit;

public interface ICategorieProduitService {

    List<CategorieProduit> retrieveAllCategorieProduits();

    CategorieProduit retrieveCategorieProduit(Long id);

    CategorieProduit addCategorieProduit(CategorieProduit categorie);

    CategorieProduit updateCategorieProduit(Long id, CategorieProduit categorie);

    void deleteCategorieProduit(Long id);
}
