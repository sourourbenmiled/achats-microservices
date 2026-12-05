package tn.esprit.achat.invoice.services;

import java.util.List;

import org.springframework.stereotype.Service;

import tn.esprit.achat.invoice.entities.Operateur;
import tn.esprit.achat.invoice.exception.ResourceNotFoundException;
import tn.esprit.achat.invoice.repositories.OperateurRepository;

@Service
public class OperateurServiceImpl implements IOperateurService {

    private final OperateurRepository repository;

    public OperateurServiceImpl(OperateurRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Operateur> retrieveAllOperateurs() {
        return repository.findAll();
    }

    @Override
    public Operateur retrieveOperateur(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Opérateur introuvable : " + id));
    }

    @Override
    public Operateur addOperateur(Operateur operateur) {
        operateur.setIdOperateur(null);
        return repository.save(operateur);
    }

    @Override
    public Operateur updateOperateur(Long id, Operateur operateur) {
        Operateur existing = retrieveOperateur(id);
        existing.setNom(operateur.getNom());
        existing.setPrenom(operateur.getPrenom());
        if (operateur.getPassword() != null) {
            existing.setPassword(operateur.getPassword());
        }
        return repository.save(existing);
    }

    @Override
    public void deleteOperateur(Long id) {
        repository.delete(retrieveOperateur(id));
    }
}
