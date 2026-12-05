package tn.esprit.achat.payment.readmodel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReglementViewRepository extends JpaRepository<ReglementView, String> {

    List<ReglementView> findByIdFacture(Long idFacture);

    @Query("SELECT COALESCE(SUM(r.montantPaye), 0) FROM ReglementView r "
            + "WHERE r.dateReglement BETWEEN :startDate AND :endDate AND r.cancelled = false")
    BigDecimal sumPaidBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
