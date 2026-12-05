package tn.esprit.achat.product.controllers;

import java.util.List;

import javax.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import tn.esprit.achat.product.entities.Produit;
import tn.esprit.achat.product.services.IProduitService;

@RestController
@RequestMapping("/products")
@Tag(name = "Gestion des produits")
public class ProduitRestController {

    private final IProduitService produitService;

    public ProduitRestController(IProduitService produitService) {
        this.produitService = produitService;
    }

    @GetMapping
    public List<Produit> getProduits() {
        return produitService.retrieveAllProduits();
    }

    @GetMapping("/{id}")
    public Produit retrieveProduit(@PathVariable("id") Long id) {
        return produitService.retrieveProduit(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Produit addProduit(@Valid @RequestBody Produit produit) {
        return produitService.addProduit(produit);
    }

    @PutMapping("/{id}")
    public Produit modifyProduit(@PathVariable("id") Long id, @Valid @RequestBody Produit produit) {
        return produitService.updateProduit(id, produit);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeProduit(@PathVariable("id") Long id) {
        produitService.deleteProduit(id);
    }

    /** Appel inter-services (Feign + Resilience4j) : vérifie que le stock existe puis l'affecte. */
    @PutMapping("/{idProduit}/stock/{idStock}")
    public Produit assignProduitToStock(@PathVariable("idProduit") Long idProduit,
            @PathVariable("idStock") Long idStock) {
        return produitService.assignProduitToStock(idProduit, idStock);
    }
}
