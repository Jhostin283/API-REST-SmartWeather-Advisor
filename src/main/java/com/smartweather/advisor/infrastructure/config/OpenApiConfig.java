package com.smartweather.advisor.infrastructure.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI smartWeatherOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("SmartWeather Advisor API")
                        .version("v1")
                        .description("""
                                API REST que consulta OpenWeatherMap y transforma datos climaticos en recomendaciones utiles.
                                La personalizacion por perfil es el valor principal del producto.
                                """)
                        .contact(new Contact()
                                .name("SmartWeather Advisor")
                                .email("soporte@smartweather.local"))
                        .license(new License()
                                .name("Uso academico")))
                .servers(List.of(new Server()
                        .url("http://localhost:8080")
                        .description("Servidor local de desarrollo")))
                .externalDocs(new ExternalDocumentation()
                        .description("Documentacion funcional del proyecto")
                        .url("/README.md"));
    }
}
