package tn.esprit.achat.stock.controllers;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.springframework.core.env.Environment;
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
import tn.esprit.achat.stock.entities.Stock;
import tn.esprit.achat.stock.services.IStockService;

@RestController
@RequestMapping("/stocks")
@Tag(name = "Gestion des stocks")
public class StockRestController {

    private final IStockService stockService;
    private final Environment environment;

    public StockRestController(IStockService stockService, Environment environment) {
        this.stockService = stockService;
        this.environment = environment;
    }

    @GetMapping
    public List<Stock> getStocks() {
        return stockService.retrieveAllStocks();
    }

    @GetMapping("/{id}")
    public Stock retrieveStock(@PathVariable("id") Long id) {
        return stockService.retrieveStock(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Stock addStock(@Valid @RequestBody Stock stock) {
        return stockService.addStock(stock);
    }

    @PutMapping("/{id}")
    public Stock modifyStock(@PathVariable("id") Long id, @Valid @RequestBody Stock stock) {
        return stockService.updateStock(id, stock);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeStock(@PathVariable("id") Long id) {
        stockService.deleteStock(id);
    }

    /** Stocks dont la quantité est inférieure à la quantité minimale. */
    @GetMapping("/status")
    public List<Stock> stocksEnRouge() {
        return stockService.retrieveStocksEnRouge();
    }

    /**
     * Identifie l'instance qui a répondu : sert à vérifier l'équilibrage de charge
     * (lancer 2 instances de stock-service sur 2 ports différents).
     */
    @GetMapping("/instance")
    public Map<String, Object> instance() {
        return Map.of(
                "service", environment.getProperty("spring.application.name", "stock-service"),
                "port", environment.getProperty("local.server.port", environment.getProperty("server.port", "?")),
                "host", hostName());
    }

    private static String hostName() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (java.net.UnknownHostException e) {
            return "unknown";
        }
    }
}
