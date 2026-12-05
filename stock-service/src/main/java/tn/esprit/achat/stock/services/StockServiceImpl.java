package tn.esprit.achat.stock.services;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import tn.esprit.achat.stock.entities.Stock;
import tn.esprit.achat.stock.exception.ResourceNotFoundException;
import tn.esprit.achat.stock.repositories.StockRepository;

@Slf4j
@Service
public class StockServiceImpl implements IStockService {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private final StockRepository stockRepository;

    public StockServiceImpl(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Override
    public List<Stock> retrieveAllStocks() {
        log.info("In method retrieveAllStocks");
        return stockRepository.findAll();
    }

    @Override
    public Stock retrieveStock(Long stockId) {
        long start = System.currentTimeMillis();
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock introuvable : " + stockId));
        log.info("retrieveStock({}) exécuté en {} ms", stockId, System.currentTimeMillis() - start);
        return stock;
    }

    @Override
    public Stock addStock(Stock stock) {
        stock.setIdStock(null);
        return stockRepository.save(stock);
    }

    @Override
    public Stock updateStock(Long stockId, Stock stock) {
        Stock existing = retrieveStock(stockId);
        existing.setLibelleStock(stock.getLibelleStock());
        existing.setQte(stock.getQte());
        existing.setQteMin(stock.getQteMin());
        return stockRepository.save(existing);
    }

    @Override
    public void deleteStock(Long stockId) {
        Stock existing = retrieveStock(stockId);
        stockRepository.delete(existing);
    }

    @Override
    public List<Stock> retrieveStocksEnRouge() {
        return stockRepository.retrieveStatusStock();
    }

    @Override
    public String retrieveStatusStock() {
        String now = LocalDateTime.now().format(FORMAT);
        String newLine = System.lineSeparator();
        StringBuilder message = new StringBuilder();
        for (Stock stock : stockRepository.retrieveStatusStock()) {
            message.append(newLine).append(now).append(newLine)
                    .append(": le stock ").append(stock.getLibelleStock())
                    .append(" a une quantité de ").append(stock.getQte())
                    .append(" inférieure à la quantité minimale de ").append(stock.getQteMin())
                    .append(newLine);
        }
        log.info(message.toString());
        return message.toString();
    }
}
