package tn.esprit.achat.payment.queries;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FindReglementsByFactureQuery {

    private Long idFacture;
}
