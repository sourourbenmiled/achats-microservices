package tn.esprit.achat.payment.queries;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** REQUÊTE : chiffre d'affaire encaissé entre deux dates (règlements non annulés). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetRevenueQuery {

    private LocalDate startDate;
    private LocalDate endDate;
}
