package io.github.rawdath28.minijira.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * Documentation interactive de l'API (Swagger UI), générée automatiquement
 * à partir des controllers : http://localhost:8080/swagger-ui.html
 *
 * <p>On déclare ici que l'API utilise un token "Bearer" : Swagger affiche
 * alors un bouton "Authorize" où coller le token reçu au login.</p>
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER = "bearerAuth";

    @Bean
    public OpenAPI miniJiraOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Mini Jira API")
                        .description("Gestion de projets et de tickets : utilisateurs, JWT, projets, "
                                + "tickets avec workflow, commentaires.")
                        .version("1.0.0")
                        .license(new License().name("MIT")))
                .components(new Components().addSecuritySchemes(BEARER, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER));
    }
}
