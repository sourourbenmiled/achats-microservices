package tn.esprit.achat.product.services;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import tn.esprit.achat.product.repositories.ProduitRepository;

/**
 * 5) Défaillance d'une DÉPENDANCE EXTERNE : la base de données MySQL est inaccessible
 * (docker stop mysql) => exception de connexion => fallback au lieu d'une erreur 500.
 */
@Slf4j
@Component
public class ResilientDatabaseProbe {

    private static final String INSTANCE = "externalDatabase";

    private final ProduitRepository produitRepository;

    public ResilientDatabaseProbe(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    @Retry(name = INSTANCE, fallbackMethod = "countFallback")
    @CircuitBreaker(name = INSTANCE)
    @RateLimiter(name = INSTANCE)
    public Map<String, Object> countProducts() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("source", "database");
        result.put("count", produitRepository.count());
        return result;
    }

    public Map<String, Object> countFallback(Throwable ex) {
        log.warn("Fallback base de données : {}", ex.getClass().getSimpleName());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("source", "fallback");
        result.put("count", null);
        result.put("reason", ex.getClass().getSimpleName());
        result.put("message", "Base de données indisponible : données non disponibles pour le moment");
        return result;
    }
}
