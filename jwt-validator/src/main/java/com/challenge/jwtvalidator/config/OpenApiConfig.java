package com.challenge.jwtvalidator.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("JWT Validador API")
                .version("1.0.0")
                .description(
                    "REST API que valida uma string JWT com base nas seguintes regras:\n\n" +
                    "- Deve ser um JWT estruturalmente válido.\n" +
                    "- Deve conter exatamente 3 reivindicações.: Name, Role, Seed\n" +
                    "- Claim `Name` não deve conter caracteres numéricos (máx. 256 caracteres)\n" +
                    "- Claim `Role` deve ser um dos: Admin, Member, External\n" +
                    "- Claim `Seed` deve ser um número primo"
                )
                .contact(new Contact().name("Candidato a ser desafiado"))
            );
    }
}
