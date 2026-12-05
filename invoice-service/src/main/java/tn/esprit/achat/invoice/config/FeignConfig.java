package tn.esprit.achat.invoice.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "tn.esprit.achat.invoice.clients")
public class FeignConfig {
}
