package com.talentolocal.config

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {

    @Bean
    fun openAPI(): OpenAPI = OpenAPI()
        .info(
            Info()
                .title("TalentoLocal API")
                .version("1.0.0")
                .description(
                    "API REST del MVP de TalentoLocal, una comunidad social educativa para compartir, " +
                        "descubrir e interactuar con contenido académico."
                )
                .contact(Contact().name("Equipo TalentoLocal").email("equipo@talentolocal.co"))
        )
        .components(
            Components().addSecuritySchemes(
                "bearerAuth",
                SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("Pegue aquí el token devuelto por /api/v1/auth/login")
            )
        )
        .addSecurityItem(SecurityRequirement().addList("bearerAuth"))
}
