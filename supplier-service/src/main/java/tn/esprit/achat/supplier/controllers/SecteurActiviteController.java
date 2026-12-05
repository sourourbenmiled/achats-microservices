package tn.esprit.achat.supplier.controllers;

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
import tn.esprit.achat.supplier.entities.SecteurActivite;
import tn.esprit.achat.supplier.services.ISecteurActiviteService;

@RestController
@RequestMapping("/sectors")
@Tag(name = "Gestion des secteurs d'activité")
public class SecteurActiviteController {

    private final ISecteurActiviteService service;

    public SecteurActiviteController(ISecteurActiviteService service) {
        this.service = service;
    }

    @GetMapping
    public List<SecteurActivite> getAll() {
        return service.retrieveAllSecteurActivite();
    }

    @GetMapping("/{id}")
    public SecteurActivite getOne(@PathVariable("id") Long id) {
        return service.retrieveSecteurActivite(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SecteurActivite add(@Valid @RequestBody SecteurActivite secteur) {
        return service.addSecteurActivite(secteur);
    }

    @PutMapping("/{id}")
    public SecteurActivite modify(@PathVariable("id") Long id, @Valid @RequestBody SecteurActivite secteur) {
        return service.updateSecteurActivite(id, secteur);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable("id") Long id) {
        service.deleteSecteurActivite(id);
    }
}
