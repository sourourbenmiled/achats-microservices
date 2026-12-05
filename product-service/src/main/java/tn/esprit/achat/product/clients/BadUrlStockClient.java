package tn.esprit.achat.product.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import tn.esprit.achat.product.dto.StockDto;

/** Client volontairement mal configuré (URL fixe erronée) : simule une ERREUR RÉSEAU. */
@FeignClient(name = "stock-bad-url", url = "${clients.stock-bad-url}")
public interface BadUrlStockClient {

    @GetMapping("/stocks/{id}")
    StockDto getStock(@PathVariable("id") Long id);
}
