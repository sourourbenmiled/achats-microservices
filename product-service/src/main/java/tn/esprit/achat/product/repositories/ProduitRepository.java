package tn.esprit.achat.product.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.esprit.achat.product.entities.Produit;

@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {
}
