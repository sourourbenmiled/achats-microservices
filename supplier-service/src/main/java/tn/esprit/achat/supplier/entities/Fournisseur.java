package tn.esprit.achat.supplier.entities;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToMany;
import javax.persistence.OneToOne;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Fournisseur. Les factures vivent dans invoice-service : elles référencent le fournisseur
 * par son identifiant (aucune relation JPA inter-services).
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Fournisseur implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idFournisseur;

    @NotBlank
    private String code;

    @NotBlank
    private String libelle;

    @Enumerated(EnumType.STRING)
    private CategorieFournisseur categorieFournisseur;

    @ManyToMany(fetch = FetchType.EAGER)
    @JsonIgnoreProperties("fournisseurs")
    private Set<SecteurActivite> secteurActivites = new HashSet<>();

    @Valid
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private DetailFournisseur detailFournisseur;
}
