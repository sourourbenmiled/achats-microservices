package tn.esprit.achat.stock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.achat.stock.entities.Stock;
import tn.esprit.achat.stock.exception.ResourceNotFoundException;
import tn.esprit.achat.stock.repositories.StockRepository;
import tn.esprit.achat.stock.services.StockServiceImpl;

@ExtendWith(MockitoExtension.class)
class StockServiceImplTest {

    @Mock
    private StockRepository stockRepository;

    @InjectMocks
    private StockServiceImpl stockService;

    @Test
    void retrieveStock_found() {
        Stock stock = new Stock(1L, "Stock A", 10, 5);
        when(stockRepository.findById(1L)).thenReturn(Optional.of(stock));

        assertEquals("Stock A", stockService.retrieveStock(1L).getLibelleStock());
    }

    @Test
    void retrieveStock_notFound_throws() {
        when(stockRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> stockService.retrieveStock(99L));
    }

    @Test
    void addStock_resetsIdAndSaves() {
        Stock input = new Stock(42L, "Stock B", 3, 1);
        when(stockRepository.save(any(Stock.class))).thenAnswer(inv -> inv.getArgument(0));

        Stock saved = stockService.addStock(input);

        assertNull(saved.getIdStock());
        verify(stockRepository).save(input);
    }

    @Test
    void updateStock_copiesFields() {
        Stock existing = new Stock(1L, "Old", 1, 1);
        when(stockRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(stockRepository.save(any(Stock.class))).thenAnswer(inv -> inv.getArgument(0));

        Stock updated = stockService.updateStock(1L, new Stock(null, "New", 20, 4));

        assertEquals("New", updated.getLibelleStock());
        assertEquals(20, updated.getQte());
        assertEquals(4, updated.getQteMin());
    }

    @Test
    void retrieveStatusStock_buildsMessageForLowStocks() {
        when(stockRepository.retrieveStatusStock()).thenReturn(List.of(new Stock(1L, "Rouge", 2, 10)));

        String message = stockService.retrieveStatusStock();

        assertTrue(message.contains("Rouge"));
        assertTrue(message.contains("quantité de 2"));
    }

    @Test
    void deleteStock_notFound_throws() {
        when(stockRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> stockService.deleteStock(5L));
    }
}
