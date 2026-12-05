package tn.esprit.achat.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.achat.payment.events.ReglementCancelledEvent;
import tn.esprit.achat.payment.events.ReglementCreatedEvent;
import tn.esprit.achat.payment.projection.ReglementProjection;
import tn.esprit.achat.payment.queries.FindReglementByIdQuery;
import tn.esprit.achat.payment.queries.GetRevenueQuery;
import tn.esprit.achat.payment.readmodel.ReglementView;
import tn.esprit.achat.payment.readmodel.ReglementViewRepository;

@ExtendWith(MockitoExtension.class)
class ReglementProjectionTest {

    private static final LocalDate DATE = LocalDate.of(2025, 3, 1);

    @Mock
    private ReglementViewRepository repository;

    @InjectMocks
    private ReglementProjection projection;

    @Test
    void createdEvent_isProjectedToReadModel() {
        projection.on(new ReglementCreatedEvent("r1", 7L, new BigDecimal("80"), new BigDecimal("20"), false, DATE));

        ArgumentCaptor<ReglementView> captor = ArgumentCaptor.forClass(ReglementView.class);
        verify(repository).save(captor.capture());
        assertEquals("r1", captor.getValue().getReglementId());
        assertEquals(7L, captor.getValue().getIdFacture());
        assertEquals(false, captor.getValue().isCancelled());
    }

    @Test
    void cancelledEvent_marksViewCancelled() {
        ReglementView view = new ReglementView("r2", 7L, BigDecimal.TEN, BigDecimal.ZERO, true, DATE, false);
        when(repository.findById("r2")).thenReturn(Optional.of(view));

        projection.on(new ReglementCancelledEvent("r2", "erreur"));

        assertTrue(view.isCancelled());
        verify(repository).save(view);
    }

    @Test
    void findById_returnsEmptyListWhenMissing() {
        when(repository.findById("zz")).thenReturn(Optional.empty());
        assertTrue(projection.handle(new FindReglementByIdQuery("zz")).isEmpty());
    }

    @Test
    void findById_returnsSingletonWhenFound() {
        ReglementView view = new ReglementView("r3", 1L, BigDecimal.ONE, BigDecimal.ZERO, true, DATE, false);
        when(repository.findById("r3")).thenReturn(Optional.of(view));
        List<ReglementView> result = projection.handle(new FindReglementByIdQuery("r3"));
        assertEquals(1, result.size());
    }

    @Test
    void revenueQuery_nullSum_becomesZero() {
        when(repository.sumPaidBetween(any(), any())).thenReturn(null);
        assertEquals(BigDecimal.ZERO, projection.handle(new GetRevenueQuery(DATE, DATE)));
    }
}
