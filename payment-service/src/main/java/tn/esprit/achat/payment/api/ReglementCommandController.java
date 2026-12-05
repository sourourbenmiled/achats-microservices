package tn.esprit.achat.payment.api;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.validation.Valid;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import tn.esprit.achat.payment.commands.CancelReglementCommand;
import tn.esprit.achat.payment.commands.CreateReglementCommand;
import tn.esprit.achat.payment.queries.FindReglementByIdQuery;
import tn.esprit.achat.payment.readmodel.ReglementView;

/** CÔTÉ COMMANDE (écriture) : n'expose que des POST qui envoient des commandes au CommandGateway. */
@RestController
@RequestMapping("/payments")
@Tag(name = "Règlements - Commandes (CQRS write side)")
public class ReglementCommandController {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;

    public ReglementCommandController(CommandGateway commandGateway, QueryGateway queryGateway) {
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> createReglement(@Valid @RequestBody CreateReglementRequest request) {
        String reglementId = UUID.randomUUID().toString();
        LocalDate date = request.getDateReglement() != null ? request.getDateReglement() : LocalDate.now();
        commandGateway.sendAndWait(new CreateReglementCommand(reglementId, request.getIdFacture(),
                request.getMontantPaye(), request.getMontantRestant(), date));
        return Map.of("reglementId", reglementId);
    }

    @PostMapping("/{reglementId}/cancel")
    public Map<String, String> cancelReglement(@PathVariable("reglementId") String reglementId,
            @RequestParam(name = "reason", defaultValue = "Annulation demandée") String reason) {
        List<ReglementView> existing = queryGateway
                .query(new FindReglementByIdQuery(reglementId), ResponseTypes.multipleInstancesOf(ReglementView.class))
                .join();
        if (existing.isEmpty()) {
            throw new ReglementNotFoundException(reglementId);
        }
        commandGateway.sendAndWait(new CancelReglementCommand(reglementId, reason));
        return Map.of("reglementId", reglementId, "status", "CANCELLED");
    }
}
