package tn.esprit.achat.invoice.dto;

import lombok.Data;

/** Vue minimale d'un fournisseur (appartient à supplier-service). */
@Data
public class SupplierDto {

    private Long idFournisseur;
    private String code;
    private String libelle;
}
