package tn.esprit.achat.payment;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import tn.esprit.achat.payment.aggregate.ReglementAggregate;
import tn.esprit.achat.payment.commands.CancelReglementCommand;
import tn.esprit.achat.payment.commands.CreateReglementCommand;
import tn.esprit.achat.payment.events.ReglementCancelledEvent;
import tn.esprit.achat.payment.events.ReglementCreatedEvent;

/** Tests "Given / When / Then" de l'aggregate avec la fixture Axon (sans Axon Server ni base de données). */
class ReglementAggregateTest {

    private static final LocalDate DATE = LocalDate.of(2025, 1, 15);

    private FixtureConfiguration<ReglementAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(ReglementAggregate.class);
    }

    @Test
    void createReglement_partialPayment_emitsCreatedEvent() {
        fixture.givenNoPriorActivity()
                .when(new CreateReglementCommand("r1", 10L, new BigDecimal("100"), new BigDecimal("50"), DATE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new ReglementCreatedEvent("r1", 10L, new BigDecimal("100"), new BigDecimal("50"),
                        false, DATE));
    }

    @Test
    void createReglement_nothingLeft_isMarkedPaid() {
        fixture.givenNoPriorActivity()
                .when(new CreateReglementCommand("r2", 10L, new BigDecimal("150"), BigDecimal.ZERO, DATE))
                .expectEvents(new ReglementCreatedEvent("r2", 10L, new BigDecimal("150"), BigDecimal.ZERO,
                        true, DATE));
    }

    @Test
    void createReglement_negativeAmount_isRejected() {
        fixture.givenNoPriorActivity()
                .when(new CreateReglementCommand("r3", 10L, new BigDecimal("-5"), BigDecimal.ZERO, DATE))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void cancelReglement_emitsCancelledEvent() {
        fixture.given(new ReglementCreatedEvent("r4", 10L, new BigDecimal("10"), BigDecimal.ZERO, true, DATE))
                .when(new CancelReglementCommand("r4", "erreur de saisie"))
                .expectEvents(new ReglementCancelledEvent("r4", "erreur de saisie"));
    }

    @Test
    void cancelReglement_twice_isRejected() {
        fixture.given(
                new ReglementCreatedEvent("r5", 10L, new BigDecimal("10"), BigDecimal.ZERO, true, DATE),
                new ReglementCancelledEvent("r5", "première annulation"))
                .when(new CancelReglementCommand("r5", "seconde annulation"))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }
}
