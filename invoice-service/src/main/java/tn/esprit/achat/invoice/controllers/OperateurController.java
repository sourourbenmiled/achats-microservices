package tn.esprit.achat.invoice.controllers;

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
import tn.esprit.achat.invoice.entities.Operateur;
import tn.esprit.achat.invoice.services.IOperateurService;

@RestController
@RequestMapping("/operators")
@Tag(name = "Gestion des opérateurs")
public class OperateurController {

    private final IOperateurService service;

    public OperateurController(IOperateurService service) {
        this.service = service;
    }

    @GetMapping
    public List<Operateur> getAll() {
        return service.retrieveAllOperateurs();
    }

    @GetMapping("/{id}")
    public Operateur getOne(@PathVariable("id") Long id) {
        return service.retrieveOperateur(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Operateur add(@Valid @RequestBody Operateur operateur) {
        return service.addOperateur(operateur);
    }

    @PutMapping("/{id}")
    public Operateur modify(@PathVariable("id") Long id, @Valid @RequestBody Operateur operateur) {
        return service.updateOperateur(id, operateur);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable("id") Long id) {
        service.deleteOperateur(id);
    }
}
