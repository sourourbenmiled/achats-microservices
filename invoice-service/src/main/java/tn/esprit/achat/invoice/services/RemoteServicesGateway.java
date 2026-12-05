package tn.esprit.achat.invoice.services;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Component;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import tn.esprit.achat.invoice.clients.PaymentClient;
import tn.esprit.achat.invoice.clients.ProductClient;
import tn.esprit.achat.invoice.clients.SupplierClient;
import tn.esprit.achat.invoice.dto.ProductDto;
import tn.esprit.achat.invoice.dto.SupplierDto;
import tn.esprit.achat.invoice.exception.ResourceNotFoundException;
import tn.esprit.achat.invoice.exception.ServiceUnavailableException;

/**
 * Appels synchrones (Feign) vers les autres microservices, protégés par Retry + CircuitBreaker.
 * Si un service distant est indisponible, on renvoie une erreur 503 explicite (pas de donnée inventée).
 */
@Slf4j
@Component
public class RemoteServicesGateway {

    private final ProductClient productClient;
    private final SupplierClient supplierClient;
    private final PaymentClient paymentClient;

    public RemoteServicesGateway(ProductClient productClient, SupplierClient supplierClient,
            PaymentClient paymentClient) {
        this.productClient = productClient;
        this.supplierClient = supplierClient;
        this.paymentClient = paymentClient;
    }

    @Retry(name = "productService", fallbackMethod = "productFallback")
    @CircuitBreaker(name = "productService")
    public ProductDto getProduct(Long idProduit) {
        return productClient.getProduct(idProduit);
    }

    @Retry(name = "supplierService", fallbackMethod = "supplierFallback")
    @CircuitBreaker(name = "supplierService")
    public SupplierDto getSupplier(Long idFournisseur) {
        return supplierClient.getSupplier(idFournisseur);
    }

    @Retry(name = "paymentService", fallbackMethod = "revenueFallback")
    @CircuitBreaker(name = "paymentService")
    public BigDecimal getRevenue(LocalDate startDate, LocalDate endDate) {
        BigDecimal revenue = paymentClient.getRevenue(startDate.toString(), endDate.toString());
        return revenue == null ? BigDecimal.ZERO : revenue;
    }

    // ------------------------------------------------------------------ fallbacks
    public ProductDto productFallback(Long idProduit, FeignException.NotFound ex) {
        throw new ResourceNotFoundException("Produit introuvable : " + idProduit);
    }

    public ProductDto productFallback(Long idProduit, Throwable ex) {
        log.warn("product-service indisponible : {}", ex.getClass().getSimpleName());
        throw new ServiceUnavailableException("product-service indisponible, réessayez plus tard");
    }

    public SupplierDto supplierFallback(Long idFournisseur, FeignException.NotFound ex) {
        throw new ResourceNotFoundException("Fournisseur introuvable : " + idFournisseur);
    }

    public SupplierDto supplierFallback(Long idFournisseur, Throwable ex) {
        log.warn("supplier-service indisponible : {}", ex.getClass().getSimpleName());
        throw new ServiceUnavailableException("supplier-service indisponible, réessayez plus tard");
    }

    public BigDecimal revenueFallback(LocalDate startDate, LocalDate endDate, Throwable ex) {
        log.warn("payment-service indisponible : {}", ex.getClass().getSimpleName());
        throw new ServiceUnavailableException("payment-service indisponible, réessayez plus tard");
    }
}
