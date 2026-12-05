package tn.esprit.achat.invoice.repositories;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import tn.esprit.achat.invoice.entities.Facture;

@Repository
public interface FactureRepository extends JpaRepository<Facture, Long> {

    List<Facture> findByIdFournisseur(Long idFournisseur);

    @Query("SELECT COALESCE(SUM(f.montantFacture), 0) FROM Facture f "
            + "WHERE f.dateCreationFacture BETWEEN :startDate AND :endDate AND f.archivee = false")
    BigDecimal getTotalFacturesEntreDeuxDates(@Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
