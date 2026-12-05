package tn.esprit.achat.payment.aggregate;

import java.math.BigDecimal;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import lombok.NoArgsConstructor;
import tn.esprit.achat.payment.commands.CancelReglementCommand;
import tn.esprit.achat.payment.commands.CreateReglementCommand;
import tn.esprit.achat.payment.events.ReglementCancelledEvent;
import tn.esprit.achat.payment.events.ReglementCreatedEvent;

/**
 * AGGREGATE : porte la logique métier (invariants) du règlement.
 *  - @CommandHandler  : décide (valide la commande puis publie un événement)
 *  - @EventSourcingHandler : applique l'événement pour reconstruire l'état (event sourcing)
 * L'état n'est jamais modifié directement par une commande : seulement par les événements.
 */
@Aggregate
@NoArgsConstructor // requis par Axon pour reconstruire l'aggregate à partir des événements
public class ReglementAggregate {

    @AggregateIdentifier
    private String reglementId;

    private boolean cancelled;

    @CommandHandler
    public ReglementAggregate(CreateReglementCommand command) {
        if (command.getIdFacture() == null) {
            throw new IllegalArgumentException("La facture est obligatoire");
        }
        if (command.getMontantPaye() == null || command.getMontantPaye().signum() <= 0) {
            throw new IllegalArgumentException("Le montant payé doit être strictement positif");
        }
        if (command.getMontantRestant() == null || command.getMontantRestant().signum() < 0) {
            throw new IllegalArgumentException("Le montant restant ne peut pas être négatif");
        }
        boolean payee = command.getMontantRestant().compareTo(BigDecimal.ZERO) == 0;
        AggregateLifecycle.apply(new ReglementCreatedEvent(
                command.getReglementId(), command.getIdFacture(), command.getMontantPaye(),
                command.getMontantRestant(), payee, command.getDateReglement()));
    }

    @CommandHandler
    public void handle(CancelReglementCommand command) {
        if (cancelled) {
            throw new IllegalStateException("Le règlement " + reglementId + " est déjà annulé");
        }
        AggregateLifecycle.apply(new ReglementCancelledEvent(reglementId, command.getReason()));
    }

    @EventSourcingHandler
    public void on(ReglementCreatedEvent event) {
        this.reglementId = event.getReglementId();
        this.cancelled = false;
    }

    @EventSourcingHandler
    public void on(ReglementCancelledEvent event) {
        this.cancelled = true;
    }
}
