package tn.esprit.achat.payment.queries;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FindReglementByIdQuery {

    private String reglementId;
}
