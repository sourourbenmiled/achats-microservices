package tn.esprit.achat.supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.achat.supplier.entities.CategorieFournisseur;
import tn.esprit.achat.supplier.entities.Fournisseur;
import tn.esprit.achat.supplier.entities.SecteurActivite;
import tn.esprit.achat.supplier.exception.ResourceNotFoundException;
import tn.esprit.achat.supplier.repositories.FournisseurRepository;
import tn.esprit.achat.supplier.repositories.SecteurActiviteRepository;
import tn.esprit.achat.supplier.services.FournisseurServiceImpl;

@ExtendWith(MockitoExtension.class)
class FournisseurServiceImplTest {

    @Mock
    private FournisseurRepository fournisseurRepository;
    @Mock
    private SecteurActiviteRepository secteurActiviteRepository;

    @InjectMocks
    private FournisseurServiceImpl service;

    @Test
    void addFournisseur_createsDetailWithCollaborationDate() {
        when(fournisseurRepository.save(any(Fournisseur.class))).thenAnswer(inv -> inv.getArgument(0));
        Fournisseur f = new Fournisseur();
        f.setIdFournisseur(10L);
        f.setCode("F1");
        f.setLibelle("Fournisseur 1");
        f.setCategorieFournisseur(CategorieFournisseur.ORDINAIRE);

        Fournisseur saved = service.addFournisseur(f);

        assertNull(saved.getIdFournisseur());
        assertNotNull(saved.getDetailFournisseur());
        assertNotNull(saved.getDetailFournisseur().getDateDebutCollaboration());
    }

    @Test
    void retrieveFournisseur_notFound() {
        when(fournisseurRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.retrieveFournisseur(1L));
    }

    @Test
    void assignSecteur_addsSectorToSupplier() {
        Fournisseur f = new Fournisseur();
        f.setIdFournisseur(1L);
        SecteurActivite s = new SecteurActivite();
        s.setIdSecteurActivite(2L);
        when(fournisseurRepository.findById(1L)).thenReturn(Optional.of(f));
        when(secteurActiviteRepository.findById(2L)).thenReturn(Optional.of(s));
        when(fournisseurRepository.save(any(Fournisseur.class))).thenAnswer(inv -> inv.getArgument(0));

        Fournisseur result = service.assignSecteurActiviteToFournisseur(2L, 1L);

        assertEquals(1, result.getSecteurActivites().size());
        assertTrue(result.getSecteurActivites().contains(s));
    }

    @Test
    void assignSecteur_unknownSector_throws() {
        Fournisseur f = new Fournisseur();
        when(fournisseurRepository.findById(1L)).thenReturn(Optional.of(f));
        when(secteurActiviteRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.assignSecteurActiviteToFournisseur(9L, 1L));
    }
}
