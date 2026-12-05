package tn.esprit.achat.product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.achat.product.dto.StockDto;
import tn.esprit.achat.product.entities.CategorieProduit;
import tn.esprit.achat.product.entities.Produit;
import tn.esprit.achat.product.exception.ResourceNotFoundException;
import tn.esprit.achat.product.exception.ServiceUnavailableException;
import tn.esprit.achat.product.repositories.CategorieProduitRepository;
import tn.esprit.achat.product.repositories.ProduitRepository;
import tn.esprit.achat.product.services.ProduitServiceImpl;
import tn.esprit.achat.product.services.ResilientStockGateway;

@ExtendWith(MockitoExtension.class)
class ProduitServiceImplTest {

    @Mock
    private ProduitRepository produitRepository;
    @Mock
    private CategorieProduitRepository categorieProduitRepository;
    @Mock
    private ResilientStockGateway stockGateway;

    @InjectMocks
    private ProduitServiceImpl produitService;

    private Produit produit() {
        Produit p = new Produit();
        p.setIdProduit(1L);
        p.setCodeProduit("P1");
        p.setLibelleProduit("Clavier");
        p.setPrix(new BigDecimal("25.5"));
        return p;
    }

    @Test
    void retrieveProduit_notFound() {
        when(produitRepository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> produitService.retrieveProduit(9L));
    }

    @Test
    void addProduit_resolvesCategory() {
        CategorieProduit ref = new CategorieProduit();
        ref.setIdCategorieProduit(3L);
        CategorieProduit managed = new CategorieProduit();
        managed.setIdCategorieProduit(3L);
        managed.setLibelleCategorie("Informatique");
        when(categorieProduitRepository.findById(3L)).thenReturn(Optional.of(managed));
        when(produitRepository.save(any(Produit.class))).thenAnswer(inv -> inv.getArgument(0));

        Produit p = produit();
        p.setCategorieProduit(ref);
        Produit saved = produitService.addProduit(p);

        assertEquals("Informatique", saved.getCategorieProduit().getLibelleCategorie());
    }

    @Test
    void addProduit_unknownCategory_throws() {
        CategorieProduit ref = new CategorieProduit();
        ref.setIdCategorieProduit(77L);
        when(categorieProduitRepository.findById(77L)).thenReturn(Optional.empty());

        Produit p = produit();
        p.setCategorieProduit(ref);

        assertThrows(ResourceNotFoundException.class, () -> produitService.addProduit(p));
        verify(produitRepository, never()).save(any());
    }

    @Test
    void assignProduitToStock_ok() {
        when(produitRepository.findById(1L)).thenReturn(Optional.of(produit()));
        when(stockGateway.getStock(5L)).thenReturn(new StockDto(5L, "Stock A", 10, 2, false, null));
        when(produitRepository.save(any(Produit.class))).thenAnswer(inv -> inv.getArgument(0));

        Produit result = produitService.assignProduitToStock(1L, 5L);

        assertEquals(5L, result.getIdStock());
    }

    @Test
    void assignProduitToStock_stockServiceDown_throws503() {
        when(produitRepository.findById(1L)).thenReturn(Optional.of(produit()));
        when(stockGateway.getStock(5L)).thenReturn(StockDto.degraded(5L, "ConnectException"));

        assertThrows(ServiceUnavailableException.class, () -> produitService.assignProduitToStock(1L, 5L));
        verify(produitRepository, never()).save(any());
    }
}
