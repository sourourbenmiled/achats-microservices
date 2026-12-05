package tn.esprit.achat.invoice.services;

import java.util.List;

import tn.esprit.achat.invoice.entities.Operateur;

public interface IOperateurService {

    List<Operateur> retrieveAllOperateurs();

    Operateur retrieveOperateur(Long id);

    Operateur addOperateur(Operateur operateur);

    Operateur updateOperateur(Long id, Operateur operateur);

    void deleteOperateur(Long id);
}
