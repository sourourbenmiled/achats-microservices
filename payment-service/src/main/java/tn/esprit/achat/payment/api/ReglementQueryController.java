package tn.esprit.achat.payment.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import tn.esprit.achat.payment.queries.FindAllReglementsQuery;
import tn.esprit.achat.payment.queries.FindReglementByIdQuery;
import tn.esprit.achat.payment.queries.FindReglementsByFactureQuery;
import tn.esprit.achat.payment.queries.GetRevenueQuery;
import tn.esprit.achat.payment.readmodel.ReglementView;

/** CÔTÉ REQUÊTE (lecture) : n'expose que des GET qui interrogent le QueryGateway (modèle de lecture). */
@RestController
@RequestMapping("/payments")
@Tag(name = "Règlements - Requêtes (CQRS read side)")
public class ReglementQueryController {

    private final QueryGateway queryGateway;

    public ReglementQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<ReglementView> findAll() {
        return queryGateway
                .query(new FindAllReglementsQuery(), ResponseTypes.multipleInstancesOf(ReglementView.class)).join();
    }

    @GetMapping("/{reglementId}")
    public ReglementView findById(@PathVariable("reglementId") String reglementId) {
        List<ReglementView> result = queryGateway
                .query(new FindReglementByIdQuery(reglementId), ResponseTypes.multipleInstancesOf(ReglementView.class))
                .join();
        if (result.isEmpty()) {
            throw new ReglementNotFoundException(reglementId);
        }
        return result.get(0);
    }

    @GetMapping("/invoice/{idFacture}")
    public List<ReglementView> findByFacture(@PathVariable("idFacture") Long idFacture) {
        return queryGateway.query(new FindReglementsByFactureQuery(idFacture),
                ResponseTypes.multipleInstancesOf(ReglementView.class)).join();
    }

    /** Utilisé par invoice-service (Feign) pour calculer le taux de recouvrement. */
    @GetMapping("/revenue")
    public BigDecimal revenue(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return queryGateway.query(new GetRevenueQuery(startDate, endDate), ResponseTypes.instanceOf(BigDecimal.class))
                .join();
    }
}
