package tn.esprit.achat.supplier.services;

import java.util.List;

import tn.esprit.achat.supplier.entities.SecteurActivite;

public interface ISecteurActiviteService {

    List<SecteurActivite> retrieveAllSecteurActivite();

    SecteurActivite retrieveSecteurActivite(Long id);

    SecteurActivite addSecteurActivite(SecteurActivite secteur);

    SecteurActivite updateSecteurActivite(Long id, SecteurActivite secteur);

    void deleteSecteurActivite(Long id);
}
