package tn.esprit.achat.product.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import tn.esprit.achat.product.dto.StockDto;
import tn.esprit.achat.product.services.ResilientDatabaseProbe;
import tn.esprit.achat.product.services.ResilientStockGateway;

/**
 * Endpoints de démonstration : un par type de défaillance demandé dans l'énoncé
 * + test de l'équilibrage de charge. Voir docs/SCENARIOS_TEST.md.
 */
@RestController
@RequestMapping("/products/resilience")
@Tag(name = "Résilience & Load balancing (démo)")
public class ResilienceDemoController {

    private final ResilientStockGateway stockGateway;
    private final ResilientDatabaseProbe databaseProbe;

    public ResilienceDemoController(ResilientStockGateway stockGateway, ResilientDatabaseProbe databaseProbe) {
        this.stockGateway = stockGateway;
        this.databaseProbe = databaseProbe;
    }

    /** 1. Disponibilité (arrêter stock-service) + Rate Limiter (appeler > 5 fois / seconde). */
    @GetMapping("/availability/{idStock}")
    public StockDto availability(@PathVariable("idStock") Long idStock) {
        return stockGateway.getStock(idStock);
    }

    /** 2. Temps de réponse (> 5 s). */
    @GetMapping("/slow")
    public StockDto slow() {
        return stockGateway.getSlowStock();
    }

    /** 3. Réponse incorrecte (données corrompues). */
    @GetMapping("/corrupt")
    public StockDto corrupt() {
        return stockGateway.getCorruptStock();
    }

    /** 4. Erreur réseau (URL mal configurée). */
    @GetMapping("/network/{idStock}")
    public StockDto network(@PathVariable("idStock") Long idStock) {
        return stockGateway.getStockViaBadUrl(idStock);
    }

    /** 5. Dépendance externe (arrêter MySQL). */
    @GetMapping("/database")
    public Map<String, Object> database() {
        return databaseProbe.countProducts();
    }

    /** Équilibrage de charge : plusieurs appels, on observe l'instance qui répond. */
    @GetMapping("/load-balancing")
    public List<Map<String, Object>> loadBalancing(@RequestParam(name = "calls", defaultValue = "6") int calls) {
        return stockGateway.callInstances(Math.min(Math.max(calls, 1), 50));
    }
}
