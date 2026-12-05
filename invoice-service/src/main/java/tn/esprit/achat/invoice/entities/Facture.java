package tn.esprit.achat.invoice.entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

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
public class Facture implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idFacture;

    @Column(precision = 15, scale = 3)
    private BigDecimal montantRemise;

    @Column(precision = 15, scale = 3)
    private BigDecimal montantFacture;

    private LocalDate dateCreationFacture;

    private LocalDate dateDerniereModificationFacture;

    private Boolean archivee = Boolean.FALSE;

    /** Référence (logique) vers supplier-service. */
    @NotNull
    private Long idFournisseur;

    @Valid
    @OneToMany(mappedBy = "facture", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Set<DetailFacture> detailsFacture = new HashSet<>();

    @ManyToOne
    @JsonIgnore
    private Operateur operateur;
}
