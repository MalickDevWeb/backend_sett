package malick.devweb.sett_back.core.config.openApi;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration OpenAPI 3.0 pour la documentation Swagger
 * Définit les informations générales de l'API et la sécurité JWT
 */
@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI customOpenAPI() {
    return new OpenAPI()
        .components(new Components()
            .addSecuritySchemes("Bearer Authentication",
                new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("Entrez le JWT token obtenu lors de l'authentification. " +
                        "Format: Authorization: Bearer <token>")))
        .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
        .info(new Info()
            .title("Sett Backend API")
            .version("1.0.0")
            .description("API Backend pour l'application Sett Services\n\n" +
                "## Authentification\n" +
                "L'API utilise une authentification basée sur OTP (One-Time Password) et JWT:\n\n" +
                "1. **Demander un OTP**: POST /api/auth/request-otp\n" +
                "2. **S'authentifier**: POST /api/auth/login (avec le code OTP)\n" +
                "3. **Utiliser le token**: Ajouter `Authorization: Bearer <token>` aux requêtes protégées\n" +
                "4. **Rafraîchir le token**: POST /api/auth/refresh (avec le refresh token)\n\n" +
                "## Token d'Accès (JWT)\n" +
                "- **Type**: Bearer Token (JWT)\n" +
                "- **Expiration**: 24 heures\n" +
                "- **Signature**: HS256\n\n" +
                "## Refresh Token\n" +
                "- **Expiration**: 7 jours\n" +
                "- **Usage**: Renouveler l'access token sans se réauthentifier\n\n" +
                "## Codes OTP\n" +
                "- **Longueur**: 6 chiffres\n" +
                "- **Expiration**: 5 minutes\n" +
                "- **Blocage**: Après 3 tentatives échouées\n\n" +
                "## Rôles\n" +
                "- **CLIENT**: Accès aux fonctionnalités client\n" +
                "- **AGENT**: Accès aux fonctionnalités agent\n" +
                "- **ADMIN**: Accès à tous les endpoints\n")
            .contact(new Contact()
                .name("Support Sett")
                .email("support@sett.com")
                .url("https://www.sett.com"))
            .license(new License()
                .name("Propriétaire")
                .url("https://www.sett.com")));
  }
}
