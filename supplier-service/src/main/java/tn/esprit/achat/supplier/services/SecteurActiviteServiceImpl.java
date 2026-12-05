package tn.esprit.achat.supplier.services;

import java.util.List;

import org.springframework.stereotype.Service;

import tn.esprit.achat.supplier.entities.SecteurActivite;
import tn.esprit.achat.supplier.exception.ResourceNotFoundException;
import tn.esprit.achat.supplier.repositories.SecteurActiviteRepository;

@Service
public class SecteurActiviteServiceImpl implements ISecteurActiviteService {

    private final SecteurActiviteRepository repository;

    public SecteurActiviteServiceImpl(SecteurActiviteRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<SecteurActivite> retrieveAllSecteurActivite() {
        return repository.findAll();
    }

    @Override
    public SecteurActivite retrieveSecteurActivite(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Secteur introuvable : " + id));
    }

    @Override
    public SecteurActivite addSecteurActivite(SecteurActivite secteur) {
        secteur.setIdSecteurActivite(null);
        return repository.save(secteur);
    }

    @Override
    public SecteurActivite updateSecteurActivite(Long id, SecteurActivite secteur) {
        SecteurActivite existing = retrieveSecteurActivite(id);
        existing.setCodeSecteurActivite(secteur.getCodeSecteurActivite());
        existing.setLibelleSecteurActivite(secteur.getLibelleSecteurActivite());
        return repository.save(existing);
    }

    @Override
    public void deleteSecteurActivite(Long id) {
        repository.delete(retrieveSecteurActivite(id));
    }
}
