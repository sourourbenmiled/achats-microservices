package tn.esprit.achat.invoice.clients;

import java.math.BigDecimal;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Côté lecture (Query) du payment-service CQRS : somme des règlements entre deux dates. */
@FeignClient(name = "payment-service")
public interface PaymentClient {

    @GetMapping("/payments/revenue")
    BigDecimal getRevenue(@RequestParam("startDate") String startDate, @RequestParam("endDate") String endDate);
}
