package tn.esprit.achat.payment.api;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PositiveOrZero;

import lombok.Data;

@Data
public class CreateReglementRequest {

    @NotNull
    private Long idFacture;

    @NotNull
    @DecimalMin(value = "0.001", message = "doit être strictement positif")
    private BigDecimal montantPaye;

    @NotNull
    @PositiveOrZero
    private BigDecimal montantRestant;

    /** Optionnelle : par défaut, la date du jour. */
    private LocalDate dateReglement;
}
