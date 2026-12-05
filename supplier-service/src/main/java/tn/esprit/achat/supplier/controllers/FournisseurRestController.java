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
import tn.esprit.achat.supplier.entities.Fournisseur;
import tn.esprit.achat.supplier.services.IFournisseurService;

@RestController
@RequestMapping("/suppliers")
@Tag(name = "Gestion des fournisseurs")
public class FournisseurRestController {

    private final IFournisseurService service;

    public FournisseurRestController(IFournisseurService service) {
        this.service = service;
    }

    @GetMapping
    public List<Fournisseur> getAll() {
        return service.retrieveAllFournisseurs();
    }

    @GetMapping("/{id}")
    public Fournisseur getOne(@PathVariable("id") Long id) {
        return service.retrieveFournisseur(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Fournisseur add(@Valid @RequestBody Fournisseur fournisseur) {
        return service.addFournisseur(fournisseur);
    }

    @PutMapping("/{id}")
    public Fournisseur modify(@PathVariable("id") Long id, @Valid @RequestBody Fournisseur fournisseur) {
        return service.updateFournisseur(id, fournisseur);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable("id") Long id) {
        service.deleteFournisseur(id);
    }

    @PutMapping("/{idFournisseur}/sectors/{idSecteurActivite}")
    public Fournisseur assignSecteur(@PathVariable("idFournisseur") Long idFournisseur,
            @PathVariable("idSecteurActivite") Long idSecteurActivite) {
        return service.assignSecteurActiviteToFournisseur(idSecteurActivite, idFournisseur);
    }
}
