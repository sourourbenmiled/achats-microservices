package tn.esprit.achat.stock.services;

import java.util.List;

import tn.esprit.achat.stock.entities.Stock;

public interface IStockService {

    List<Stock> retrieveAllStocks();

    Stock retrieveStock(Long stockId);

    Stock addStock(Stock stock);

    Stock updateStock(Long stockId, Stock stock);

    void deleteStock(Long stockId);

    List<Stock> retrieveStocksEnRouge();

    String retrieveStatusStock();
}
