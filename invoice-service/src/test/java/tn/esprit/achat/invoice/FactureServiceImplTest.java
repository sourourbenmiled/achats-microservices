package tn.esprit.achat.invoice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.achat.invoice.dto.ProductDto;
import tn.esprit.achat.invoice.dto.SupplierDto;
import tn.esprit.achat.invoice.entities.DetailFacture;
import tn.esprit.achat.invoice.entities.Facture;
import tn.esprit.achat.invoice.exception.ResourceNotFoundException;
import tn.esprit.achat.invoice.exception.ServiceUnavailableException;
import tn.esprit.achat.invoice.repositories.FactureRepository;
import tn.esprit.achat.invoice.repositories.OperateurRepository;
import tn.esprit.achat.invoice.services.FactureServiceImpl;
import tn.esprit.achat.invoice.services.RemoteServicesGateway;

@ExtendWith(MockitoExtension.class)
class FactureServiceImplTest {

    @Mock
    private FactureRepository factureRepository;
    @Mock
    private OperateurRepository operateurRepository;
    @Mock
    private RemoteServicesGateway remote;

    @InjectMocks
    private FactureServiceImpl service;

    private ProductDto product(long id, String prix) {
        ProductDto p = new ProductDto();
        p.setIdProduit(id);
        p.setPrix(new BigDecimal(prix));
        return p;
    }

    private DetailFacture detail(long idProduit, int qte, Integer remise) {
        DetailFacture d = new DetailFacture();
        d.setIdProduit(idProduit);
        d.setQteCommandee(qte);
        d.setPourcentageRemise(remise);
        return d;
    }

    @Test
    void addFacture_computesAmountsAndDiscounts() {
        when(remote.getSupplier(1L)).thenReturn(new SupplierDto());
        when(remote.getProduct(10L)).thenReturn(product(10L, "100"));
        when(remote.getProduct(11L)).thenReturn(product(11L, "50"));
        when(factureRepository.save(any(Facture.class))).thenAnswer(inv -> inv.getArgument(0));

        Facture f = new Facture();
        f.setIdFournisseur(1L);
        Set<DetailFacture> details = new HashSet<>();
        details.add(detail(10L, 2, 10));   // 200 - 20 = 180
        details.add(detail(11L, 1, null)); // 50
        f.setDetailsFacture(details);

        Facture saved = service.addFacture(f);

        assertEquals(0, new BigDecimal("230").compareTo(saved.getMontantFacture()));
        assertEquals(0, new BigDecimal("20").compareTo(saved.getMontantRemise()));
        assertFalse(saved.getArchivee());
        assertEquals(LocalDate.now(), saved.getDateCreationFacture());
        saved.getDetailsFacture().forEach(d -> assertEquals(saved, d.getFacture()));
    }

    @Test
    void addFacture_unknownSupplier_isRejected() {
        when(remote.getSupplier(99L)).thenThrow(new ResourceNotFoundException("Fournisseur introuvable : 99"));
        Facture f = new Facture();
        f.setIdFournisseur(99L);

        assertThrows(ResourceNotFoundException.class, () -> service.addFacture(f));
        verify(factureRepository, never()).save(any());
    }

    @Test
    void cancelFacture_archivesInvoice() {
        Facture f = new Facture();
        f.setIdFacture(1L);
        when(factureRepository.findById(1L)).thenReturn(Optional.of(f));

        service.cancelFacture(1L);

        assertTrue(f.getArchivee());
        verify(factureRepository).save(f);
    }

    @Test
    void pourcentageRecouvrement_computesRate() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 12, 31);
        when(factureRepository.getTotalFacturesEntreDeuxDates(start, end)).thenReturn(new BigDecimal("200"));
        when(remote.getRevenue(start, end)).thenReturn(new BigDecimal("50"));

        assertEquals(0, new BigDecimal("25.00").compareTo(service.pourcentageRecouvrement(start, end)));
    }

    @Test
    void pourcentageRecouvrement_noInvoices_returnsZeroWithoutRemoteCall() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 1, 31);
        when(factureRepository.getTotalFacturesEntreDeuxDates(start, end)).thenReturn(BigDecimal.ZERO);

        assertEquals(0, BigDecimal.ZERO.compareTo(service.pourcentageRecouvrement(start, end)));
        verify(remote, never()).getRevenue(any(), any());
    }

    @Test
    void pourcentageRecouvrement_paymentServiceDown_propagates503() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 1, 31);
        when(factureRepository.getTotalFacturesEntreDeuxDates(start, end)).thenReturn(new BigDecimal("10"));
        when(remote.getRevenue(start, end)).thenThrow(new ServiceUnavailableException("payment-service indisponible"));

        assertThrows(ServiceUnavailableException.class, () -> service.pourcentageRecouvrement(start, end));
    }
}
