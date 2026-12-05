package tn.esprit.achat.invoice.entities;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetailFacture implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDetailFacture;

    @NotNull
    @Positive
    private Integer qteCommandee;

    /** Calculé par le service : (prix x quantité) - remise. */
    @Column(precision = 15, scale = 3)
    private BigDecimal prixTotalDetail;

    @Min(0)
    @Max(100)
    private Integer pourcentageRemise;

    @Column(precision = 15, scale = 3)
    private BigDecimal montantRemise;

    /** Référence (logique) vers product-service. */
    @NotNull
    private Long idProduit;

    @ManyToOne
    @JsonIgnore
    private Facture facture;
}
