package tn.esprit.achat.product.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Représentation locale d'un stock distant (le produit ne connaît le stock que par son identifiant). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockDto {

    private Long idStock;
    private String libelleStock;
    private Integer qte;
    private Integer qteMin;

    /** true si la valeur provient d'un fallback (service distant indisponible). */
    private boolean degraded;
    private String reason;

    public static StockDto degraded(Long idStock, String reason) {
        return new StockDto(idStock, "INDISPONIBLE", null, null, true, reason);
    }
}
