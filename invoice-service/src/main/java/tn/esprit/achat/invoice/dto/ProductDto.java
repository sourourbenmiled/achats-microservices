package tn.esprit.achat.invoice.dto;

import java.math.BigDecimal;

import lombok.Data;

/** Vue minimale d'un produit (appartient à product-service). */
@Data
public class ProductDto {

    private Long idProduit;
    private String libelleProduit;
    private BigDecimal prix;
}
