package tn.esprit.achat.stock.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

    /** Serveur relatif "/" : le "Try it out" de Swagger fonctionne en direct comme via la Gateway. */
    @Bean
    public OpenAPI stockOpenApi() {
        return new OpenAPI()
                .info(new Info().title("Stock Service").version("1.0.0")
                        .description("Gestion des stocks (microservice)"))
                .addServersItem(new Server().url("/"));
    }
}
