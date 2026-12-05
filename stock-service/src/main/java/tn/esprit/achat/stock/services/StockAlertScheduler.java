package tn.esprit.achat.stock.services;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Spring Scheduler : compare la quantité de chaque stock à sa quantité minimale
 * et trace les stocks en alerte. Une méthode planifiée est sans paramètre et sans retour.
 */
@Component
public class StockAlertScheduler {

    private final IStockService stockService;

    public StockAlertScheduler(IStockService stockService) {
        this.stockService = stockService;
    }

    @Scheduled(cron = "${stock.alert.cron:0 * * * * *}")
    public void alertLowStocks() {
        stockService.retrieveStatusStock();
    }
}
