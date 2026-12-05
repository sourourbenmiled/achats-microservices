package tn.esprit.achat.invoice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.esprit.achat.invoice.entities.Operateur;

@Repository
public interface OperateurRepository extends JpaRepository<Operateur, Long> {
}
