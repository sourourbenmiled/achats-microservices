package tn.esprit.achat.stock.controllers;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import tn.esprit.achat.stock.entities.Stock;

/**
 * Simulation de défaillances pour les démonstrations de résilience (chaos.enabled=true).
 * NE JAMAIS activer en production.
 */
@RestController
@RequestMapping("/stocks/chaos")
@ConditionalOnProperty(name = "chaos.enabled", havingValue = "true")
@Tag(name = "Chaos (démo résilience)")
public class ChaosController {

    /** Défaillance de TEMPS DE RÉPONSE : 6 s > readTimeout Feign (5 s). */
    @GetMapping("/slow")
    public Stock slow() throws InterruptedException {
        Thread.sleep(6000);
        return new Stock(0L, "lent", 10, 1);
    }

    /** Erreur serveur (500). */
    @GetMapping("/error")
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String error() {
        throw new IllegalStateException("Panne simulée du stock-service");
    }

    /** RÉPONSE INCORRECTE : donnée corrompue (quantité négative). */
    @GetMapping("/corrupt")
    public Stock corrupt() {
        return new Stock(-1L, "corrompu", -999, null);
    }
}
