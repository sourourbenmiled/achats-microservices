package tn.esprit.achat.payment.api;

public class ReglementNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ReglementNotFoundException(String reglementId) {
        super("Règlement introuvable : " + reglementId);
    }
}
