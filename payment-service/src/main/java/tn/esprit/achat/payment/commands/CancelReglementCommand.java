package tn.esprit.achat.payment.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import lombok.AllArgsConstructor;
import lombok.Data;

/** COMMANDE : annuler un règlement existant. */
@Data
@AllArgsConstructor
public class CancelReglementCommand {

    @TargetAggregateIdentifier
    private String reglementId;

    private String reason;
}
