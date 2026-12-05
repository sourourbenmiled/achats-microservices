package tn.esprit.achat.payment.events;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** ÉVÉNEMENT : fait passé et immuable (un règlement a été créé). Stocké dans l'Event Store. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReglementCreatedEvent {

    private String reglementId;
    private Long idFacture;
    private BigDecimal montantPaye;
    private BigDecimal montantRestant;
    private boolean payee;
    private LocalDate dateReglement;
}
