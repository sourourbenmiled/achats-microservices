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
import tn.esprit.achat.product.entities.CategorieProduit;
import tn.esprit.achat.product.services.ICategorieProduitService;

@RestController
@RequestMapping("/categories")
@Tag(name = "Gestion des catégories de produit")
public class CategorieProduitController {

    private final ICategorieProduitService service;

    public CategorieProduitController(ICategorieProduitService service) {
        this.service = service;
    }

    @GetMapping
    public List<CategorieProduit> getAll() {
        return service.retrieveAllCategorieProduits();
    }

    @GetMapping("/{id}")
    public CategorieProduit getOne(@PathVariable("id") Long id) {
        return service.retrieveCategorieProduit(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategorieProduit add(@Valid @RequestBody CategorieProduit categorie) {
        return service.addCategorieProduit(categorie);
    }

    @PutMapping("/{id}")
    public CategorieProduit modify(@PathVariable("id") Long id, @Valid @RequestBody CategorieProduit categorie) {
        return service.updateCategorieProduit(id, categorie);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable("id") Long id) {
        service.deleteCategorieProduit(id);
    }
}
