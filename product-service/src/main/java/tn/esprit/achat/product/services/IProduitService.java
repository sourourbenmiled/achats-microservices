package tn.esprit.achat.product.services;

import java.util.List;

import tn.esprit.achat.product.entities.Produit;

public interface IProduitService {

    List<Produit> retrieveAllProduits();

    Produit retrieveProduit(Long produitId);

    Produit addProduit(Produit produit);

    Produit updateProduit(Long produitId, Produit produit);

    void deleteProduit(Long produitId);

    Produit assignProduitToStock(Long idProduit, Long idStock);
}
