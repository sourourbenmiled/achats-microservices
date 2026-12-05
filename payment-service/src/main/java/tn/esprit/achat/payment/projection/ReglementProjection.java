package tn.esprit.achat.payment.projection;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import tn.esprit.achat.payment.events.ReglementCancelledEvent;
import tn.esprit.achat.payment.events.ReglementCreatedEvent;
import tn.esprit.achat.payment.queries.FindAllReglementsQuery;
import tn.esprit.achat.payment.queries.FindReglementByIdQuery;
import tn.esprit.achat.payment.queries.FindReglementsByFactureQuery;
import tn.esprit.achat.payment.queries.GetRevenueQuery;
import tn.esprit.achat.payment.readmodel.ReglementView;
import tn.esprit.achat.payment.readmodel.ReglementViewRepository;

/**
 * PROJECTEUR :
 *  - @EventHandler : met à jour le modèle de lecture MySQL à partir des événements
 *  - @QueryHandler : répond aux requêtes (côté Query de CQRS)
 *  - @ResetHandler : permet de rejouer tous les événements (replay) pour reconstruire la projection
 */
@Slf4j
@Component
@ProcessingGroup("reglement-projection")
public class ReglementProjection {

    private final ReglementViewRepository repository;

    public ReglementProjection(ReglementViewRepository repository) {
        this.repository = repository;
    }

    // ------------------------------------------------------------ côté événements
    @EventHandler
    public void on(ReglementCreatedEvent event) {
        log.info("Projection : règlement créé {}", event.getReglementId());
        repository.save(new ReglementView(event.getReglementId(), event.getIdFacture(), event.getMontantPaye(),
                event.getMontantRestant(), event.isPayee(), event.getDateReglement(), false));
    }

    @EventHandler
    public void on(ReglementCancelledEvent event) {
        log.info("Projection : règlement annulé {}", event.getReglementId());
        repository.findById(event.getReglementId()).ifPresent(view -> {
            view.setCancelled(true);
            repository.save(view);
        });
    }

    @ResetHandler
    public void reset() {
        repository.deleteAll();
    }

    // ------------------------------------------------------------ côté requêtes
    @QueryHandler
    public List<ReglementView> handle(FindAllReglementsQuery query) {
        return repository.findAll();
    }

    /** Renvoie une liste de 0 ou 1 élément (évite de transporter une valeur null entre Axon et le client). */
    @QueryHandler
    public List<ReglementView> handle(FindReglementByIdQuery query) {
        return repository.findById(query.getReglementId())
                .map(Collections::singletonList)
                .orElseGet(Collections::emptyList);
    }

    @QueryHandler
    public List<ReglementView> handle(FindReglementsByFactureQuery query) {
        return repository.findByIdFacture(query.getIdFacture());
    }

    @QueryHandler
    public BigDecimal handle(GetRevenueQuery query) {
        BigDecimal total = repository.sumPaidBetween(query.getStartDate(), query.getEndDate());
        return total == null ? BigDecimal.ZERO : total;
    }
}
