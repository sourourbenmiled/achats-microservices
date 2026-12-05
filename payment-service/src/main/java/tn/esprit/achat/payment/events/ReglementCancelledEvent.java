package tn.esprit.achat.payment.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReglementCancelledEvent {

    private String reglementId;
    private String reason;
}
