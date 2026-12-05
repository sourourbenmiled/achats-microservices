package tn.esprit.achat.stock.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import tn.esprit.achat.stock.entities.Stock;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    /** Stocks "en rouge" : quantité inférieure à la quantité minimale tolérée. */
    @Query("SELECT s FROM Stock s WHERE s.qte < s.qteMin")
    List<Stock> retrieveStatusStock();
}
