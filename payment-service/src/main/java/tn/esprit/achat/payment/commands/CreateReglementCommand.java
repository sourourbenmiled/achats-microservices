package tn.esprit.achat.payment.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import lombok.AllArgsConstructor;
import lombok.Data;

/** COMMANDE : intention de créer un règlement (peut être refusée par l'aggregate). */
@Data
@AllArgsConstructor
public class CreateReglementCommand {

    @TargetAggregateIdentifier
    private String reglementId;

    private Long idFacture;
    private BigDecimal montantPaye;
    private BigDecimal montantRestant;
    private LocalDate dateReglement;
}
