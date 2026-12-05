package tn.esprit.achat.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

/**
 * payment-service : Règlements en CQRS + Event Sourcing avec Axon Framework.
 *
 *  Côté COMMANDE : REST -> CommandGateway -> Aggregate -> Événements (stockés dans Axon Server)
 *  Côté REQUÊTE  : Événements -> Projection (MySQL) -> @QueryHandler -> REST
 *
 * @EntityScan : notre modèle de lecture + la table des "tracking tokens" d'Axon (position de lecture du
 * processeur d'événements, persistée dans MySQL).
 */
@SpringBootApplication
@EntityScan(basePackages = {
        "tn.esprit.achat.payment",
        "org.axonframework.eventhandling.tokenstore.jpa"
})
public class PaymentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
