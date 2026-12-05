package tn.esprit.achat.product.services;

import java.util.List;

import org.springframework.stereotype.Service;

import tn.esprit.achat.product.entities.CategorieProduit;
import tn.esprit.achat.product.exception.ResourceNotFoundException;
import tn.esprit.achat.product.repositories.CategorieProduitRepository;

@Service
public class CategorieProduitServiceImpl implements ICategorieProduitService {

    private final CategorieProduitRepository repository;

    public CategorieProduitServiceImpl(CategorieProduitRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<CategorieProduit> retrieveAllCategorieProduits() {
        return repository.findAll();
    }

    @Override
    public CategorieProduit retrieveCategorieProduit(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie introuvable : " + id));
    }

    @Override
    public CategorieProduit addCategorieProduit(CategorieProduit categorie) {
        categorie.setIdCategorieProduit(null);
        return repository.save(categorie);
    }

    @Override
    public CategorieProduit updateCategorieProduit(Long id, CategorieProduit categorie) {
        CategorieProduit existing = retrieveCategorieProduit(id);
        existing.setCodeCategorie(categorie.getCodeCategorie());
        existing.setLibelleCategorie(categorie.getLibelleCategorie());
        return repository.save(existing);
    }

    @Override
    public void deleteCategorieProduit(Long id) {
        repository.delete(retrieveCategorieProduit(id));
    }
}
