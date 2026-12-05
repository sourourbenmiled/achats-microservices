package tn.esprit.achat.product.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;
import tn.esprit.achat.product.dto.StockDto;
import tn.esprit.achat.product.entities.CategorieProduit;
import tn.esprit.achat.product.entities.Produit;
import tn.esprit.achat.product.exception.ResourceNotFoundException;
import tn.esprit.achat.product.exception.ServiceUnavailableException;
import tn.esprit.achat.product.repositories.CategorieProduitRepository;
import tn.esprit.achat.product.repositories.ProduitRepository;

@Slf4j
@Service
@Transactional
public class ProduitServiceImpl implements IProduitService {

    private final ProduitRepository produitRepository;
    private final CategorieProduitRepository categorieProduitRepository;
    private final ResilientStockGateway stockGateway;

    public ProduitServiceImpl(ProduitRepository produitRepository,
            CategorieProduitRepository categorieProduitRepository,
            ResilientStockGateway stockGateway) {
        this.produitRepository = produitRepository;
        this.categorieProduitRepository = categorieProduitRepository;
        this.stockGateway = stockGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Produit> retrieveAllProduits() {
        return produitRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Produit retrieveProduit(Long produitId) {
        return produitRepository.findById(produitId)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable : " + produitId));
    }

    @Override
    public Produit addProduit(Produit produit) {
        produit.setIdProduit(null);
        produit.setCategorieProduit(resolveCategorie(produit.getCategorieProduit()));
        return produitRepository.save(produit);
    }

    @Override
    public Produit updateProduit(Long produitId, Produit produit) {
        Produit existing = retrieveProduit(produitId);
        existing.setCodeProduit(produit.getCodeProduit());
        existing.setLibelleProduit(produit.getLibelleProduit());
        existing.setPrix(produit.getPrix());
        if (produit.getCategorieProduit() != null) {
            existing.setCategorieProduit(resolveCategorie(produit.getCategorieProduit()));
        }
        return produitRepository.save(existing);
    }

    @Override
    public void deleteProduit(Long produitId) {
        produitRepository.delete(retrieveProduit(produitId));
    }

    /**
     * Affecte un produit à un stock (autre microservice). Le stock est d'abord vérifié
     * via Feign + Resilience4j ; si stock-service est indisponible, l'opération est refusée (503).
     */
    @Override
    public Produit assignProduitToStock(Long idProduit, Long idStock) {
        Produit produit = retrieveProduit(idProduit);
        StockDto stock = stockGateway.getStock(idStock);
        if (stock.isDegraded()) {
            throw new ServiceUnavailableException(
                    "stock-service indisponible (" + stock.getReason() + ") : affectation impossible pour le moment");
        }
        produit.setIdStock(stock.getIdStock());
        return produitRepository.save(produit);
    }

    private CategorieProduit resolveCategorie(CategorieProduit categorie) {
        if (categorie == null || categorie.getIdCategorieProduit() == null) {
            return null;
        }
        return categorieProduitRepository.findById(categorie.getIdCategorieProduit())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Catégorie introuvable : " + categorie.getIdCategorieProduit()));
    }
}
