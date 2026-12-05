package tn.esprit.achat.payment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI paymentOpenApi() {
        return new OpenAPI()
                .info(new Info().title("Payment Service").version("1.0.0")
                        .description("Règlements en CQRS / Event Sourcing (Axon Framework)"))
                .addServersItem(new Server().url("/"));
    }
}
