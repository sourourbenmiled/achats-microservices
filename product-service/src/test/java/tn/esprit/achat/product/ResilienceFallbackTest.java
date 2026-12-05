package tn.esprit.achat.product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.ConnectException;

import org.junit.jupiter.api.Test;

import tn.esprit.achat.product.clients.BadUrlStockClient;
import tn.esprit.achat.product.clients.StockClient;
import tn.esprit.achat.product.dto.StockDto;
import tn.esprit.achat.product.exception.InvalidResponseException;
import tn.esprit.achat.product.services.ResilientStockGateway;

/** Teste la logique de validation / fallback hors contexte Spring (sans aspects Resilience4j). */
class ResilienceFallbackTest {

    private final StockClient stockClient = mock(StockClient.class);
    private final BadUrlStockClient badUrlClient = mock(BadUrlStockClient.class);
    private final ResilientStockGateway gateway = new ResilientStockGateway(stockClient, badUrlClient);

    @Test
    void validResponse_isReturned() {
        when(stockClient.getStock(1L)).thenReturn(new StockDto(1L, "A", 10, 2, false, null));
        assertEquals(10, gateway.getStock(1L).getQte());
    }

    @Test
    void corruptedResponse_isRejected() {
        when(stockClient.corrupt()).thenReturn(new StockDto(-1L, "corrompu", -999, null, false, null));
        assertThrows(InvalidResponseException.class, gateway::getCorruptStock);
    }

    @Test
    void nullResponse_isRejected() {
        when(stockClient.getStock(anyLong())).thenReturn(null);
        assertThrows(InvalidResponseException.class, () -> gateway.getStock(2L));
    }

    @Test
    void fallback_returnsDegradedStock() {
        StockDto dto = gateway.stockFallback(7L, new ConnectException("refused"));
        assertTrue(dto.isDegraded());
        assertEquals("ConnectException", dto.getReason());
    }
}
