package tn.esprit.achat.payment.config;

import org.axonframework.serialization.Serializer;
import org.axonframework.serialization.json.JacksonSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class AxonConfig {

    /**
     * Sérialisation JSON des commandes/événements/requêtes (lisible dans Axon Server et compatible Java 17,
     * contrairement à XStream par défaut). On réutilise l'ObjectMapper de Spring (module java.time inclus).
     */
    @Bean
    @Primary
    public Serializer axonJacksonSerializer(ObjectMapper objectMapper) {
        return JacksonSerializer.builder().objectMapper(objectMapper).build();
    }
}
