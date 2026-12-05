package tn.esprit.achat.supplier.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.esprit.achat.supplier.entities.SecteurActivite;

@Repository
public interface SecteurActiviteRepository extends JpaRepository<SecteurActivite, Long> {
}
