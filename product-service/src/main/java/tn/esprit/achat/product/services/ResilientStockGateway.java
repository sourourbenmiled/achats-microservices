package tn.esprit.achat.product.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import tn.esprit.achat.product.clients.BadUrlStockClient;
import tn.esprit.achat.product.clients.StockClient;
import tn.esprit.achat.product.dto.StockDto;
import tn.esprit.achat.product.exception.InvalidResponseException;
import tn.esprit.achat.product.exception.ResourceNotFoundException;

/**
 * Façade résiliente vers stock-service.
 *
 * Les 3 annotations Resilience4j sont configurées dans product-service.yml (instance "stockService") :
 *  - @Retry          : 3 tentatives, 500 ms de pause
 *  - @CircuitBreaker : coupe les appels en cas d'échecs persistants (CLOSED -> OPEN -> HALF_OPEN)
 *  - @RateLimiter    : 5 requêtes / seconde
 *
 * Le fallback est déclaré sur @Retry (annotation la plus externe) : il n'est appelé qu'une fois
 * toutes les tentatives épuisées, ou immédiatement si le circuit est ouvert / le quota dépassé.
 */
@Slf4j
@Component
public class ResilientStockGateway {

    private static final String INSTANCE = "stockService";

    private final StockClient stockClient;
    private final BadUrlStockClient badUrlStockClient;

    public ResilientStockGateway(StockClient stockClient, BadUrlStockClient badUrlStockClient) {
        this.stockClient = stockClient;
        this.badUrlStockClient = badUrlStockClient;
    }

    /** 1) Défaillance de DISPONIBILITÉ : stock-service arrêté => ConnectException / "no instance". */
    @Retry(name = INSTANCE, fallbackMethod = "stockFallback")
    @CircuitBreaker(name = INSTANCE)
    @RateLimiter(name = INSTANCE)
    public StockDto getStock(Long idStock) {
        return validate(stockClient.getStock(idStock));
    }

    /** 2) Défaillance de TEMPS DE RÉPONSE : l'endpoint met 6 s, le timeout Feign est de 5 s. */
    @Retry(name = INSTANCE, fallbackMethod = "chaosFallback")
    @CircuitBreaker(name = INSTANCE)
    @RateLimiter(name = INSTANCE)
    public StockDto getSlowStock() {
        return validate(stockClient.slow());
    }

    /** 3) RÉPONSE INCORRECTE : données corrompues (quantité négative) détectées par validate(). */
    @Retry(name = INSTANCE, fallbackMethod = "chaosFallback")
    @CircuitBreaker(name = INSTANCE)
    @RateLimiter(name = INSTANCE)
    public StockDto getCorruptStock() {
        return validate(stockClient.corrupt());
    }

    /** 4) ERREUR RÉSEAU : URL mal configurée (hôte inexistant) => UnknownHostException. */
    @Retry(name = INSTANCE, fallbackMethod = "stockFallback")
    @CircuitBreaker(name = INSTANCE)
    @RateLimiter(name = INSTANCE)
    public StockDto getStockViaBadUrl(Long idStock) {
        return validate(badUrlStockClient.getStock(idStock));
    }

    /** Appelle N fois /stocks/instance : permet de visualiser l'équilibrage entre instances. */
    public List<Map<String, Object>> callInstances(int calls) {
        List<Map<String, Object>> answers = new ArrayList<>();
        for (int i = 0; i < calls; i++) {
            answers.add(stockClient.instance());
        }
        return answers;
    }

    // ------------------------------------------------------------------ validation
    private StockDto validate(StockDto stock) {
        if (stock == null || stock.getIdStock() == null || stock.getIdStock() < 0
                || stock.getQte() == null || stock.getQte() < 0 || stock.getQteMin() == null) {
            throw new InvalidResponseException("Réponse incorrecte de stock-service : " + stock);
        }
        return stock;
    }

    // ------------------------------------------------------------------ fallbacks
    /** Une 404 est une réponse métier : on la propage sans dégrader. (Le plus spécifique est choisi.) */
    public StockDto stockFallback(Long idStock, FeignException.NotFound ex) {
        throw new ResourceNotFoundException("Stock introuvable : " + idStock);
    }

    public StockDto stockFallback(Long idStock, Throwable ex) {
        log.warn("Fallback stock({}) : {} - {}", idStock, ex.getClass().getSimpleName(), ex.getMessage());
        return StockDto.degraded(idStock, ex.getClass().getSimpleName());
    }

    public StockDto chaosFallback(Throwable ex) {
        log.warn("Fallback chaos : {} - {}", ex.getClass().getSimpleName(), ex.getMessage());
        return StockDto.degraded(null, ex.getClass().getSimpleName());
    }
}
