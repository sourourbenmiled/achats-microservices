package tn.esprit.achat.product.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI productOpenApi() {
        return new OpenAPI()
                .info(new Info().title("Product Service").version("1.0.0")
                        .description("Produits et catégories (résilience Resilience4j + Feign)"))
                .addServersItem(new Server().url("/"));
    }
}
