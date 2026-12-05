package tn.esprit.achat.product.entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Produit. Le stock vit dans un AUTRE microservice (base différente) : on ne garde donc
 * que son identifiant (idStock), jamais une relation JPA.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Produit implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProduit;

    @NotBlank
    private String codeProduit;

    @NotBlank
    private String libelleProduit;

    @NotNull
    @DecimalMin("0.0")
    @Column(precision = 15, scale = 3)
    private BigDecimal prix;

    private LocalDate dateCreation;

    private LocalDate dateDerniereModification;

    /** Référence (logique) vers stock-service. */
    private Long idStock;

    @ManyToOne
    private CategorieProduit categorieProduit;

    @PrePersist
    void onCreate() {
        LocalDate today = LocalDate.now();
        this.dateCreation = today;
        this.dateDerniereModification = today;
    }

    @PreUpdate
    void onUpdate() {
        this.dateDerniereModification = LocalDate.now();
    }
}
