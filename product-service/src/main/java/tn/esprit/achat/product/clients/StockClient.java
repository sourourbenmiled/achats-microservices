package tn.esprit.achat.product.clients;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import tn.esprit.achat.product.dto.StockDto;

/**
 * Client Feign déclaratif vers stock-service. Le nom "stock-service" est résolu via Eureka
 * et l'équilibrage de charge est assuré par Spring Cloud LoadBalancer (remplaçant de Ribbon).
 */
@FeignClient(name = "stock-service")
public interface StockClient {

    @GetMapping("/stocks/{id}")
    StockDto getStock(@PathVariable("id") Long id);

    @GetMapping("/stocks/chaos/slow")
    StockDto slow();

    @GetMapping("/stocks/chaos/corrupt")
    StockDto corrupt();

    @GetMapping("/stocks/instance")
    Map<String, Object> instance();
}
