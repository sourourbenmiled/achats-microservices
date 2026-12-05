package tn.esprit.achat.payment.readmodel;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** MODÈLE DE LECTURE (projection) stocké dans MySQL, alimenté uniquement par les événements. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class ReglementView implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    private String reglementId;

    private Long idFacture;

    @Column(precision = 15, scale = 3)
    private BigDecimal montantPaye;

    @Column(precision = 15, scale = 3)
    private BigDecimal montantRestant;

    private boolean payee;

    private LocalDate dateReglement;

    private boolean cancelled;
}
