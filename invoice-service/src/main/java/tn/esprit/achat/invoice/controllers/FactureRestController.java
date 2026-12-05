package tn.esprit.achat.invoice.controllers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import javax.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import tn.esprit.achat.invoice.entities.Facture;
import tn.esprit.achat.invoice.services.IFactureService;

@RestController
@RequestMapping("/invoices")
@Tag(name = "Gestion des factures")
public class FactureRestController {

    private final IFactureService factureService;

    public FactureRestController(IFactureService factureService) {
        this.factureService = factureService;
    }

    @GetMapping
    public List<Facture> getFactures() {
        return factureService.retrieveAllFactures();
    }

    @GetMapping("/{id}")
    public Facture retrieveFacture(@PathVariable("id") Long id) {
        return factureService.retrieveFacture(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Facture addFacture(@Valid @RequestBody Facture facture) {
        return factureService.addFacture(facture);
    }

    /** Une facture saisie par erreur est annulée (archivée), pas supprimée. */
    @PutMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelFacture(@PathVariable("id") Long id) {
        factureService.cancelFacture(id);
    }

    @GetMapping("/supplier/{idFournisseur}")
    public List<Facture> getFactureByFournisseur(@PathVariable("idFournisseur") Long idFournisseur) {
        return factureService.getFacturesByFournisseur(idFournisseur);
    }

    @PutMapping("/{idFacture}/operator/{idOperateur}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignOperateurToFacture(@PathVariable("idFacture") Long idFacture,
            @PathVariable("idOperateur") Long idOperateur) {
        factureService.assignOperateurToFacture(idOperateur, idFacture);
    }

    /** Ex. : /invoices/recovery-rate?startDate=2025-01-01&endDate=2025-12-31 */
    @GetMapping("/recovery-rate")
    public BigDecimal pourcentageRecouvrement(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return factureService.pourcentageRecouvrement(startDate, endDate);
    }
}
