package tn.esprit.achat.product.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

/** Active les clients Feign (communication synchrone REST entre microservices). */
@Configuration
@EnableFeignClients(basePackages = "tn.esprit.achat.product.clients")
public class FeignConfig {
}
