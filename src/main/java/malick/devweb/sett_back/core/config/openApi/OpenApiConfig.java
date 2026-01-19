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
                "## 🌍 Géographie Sénégalaise Intégrée\n" +
                "L'API inclut maintenant une base de données géographique complète du Sénégal :\n\n" +
                "### Régions couvertes :\n" +
                "- **Dakar** : 4 départements, 19 communes, 200+ quartiers\n" +
                "- **Thiès** : 4 départements, 13 communes, 500+ quartiers\n" +
                "- **Diourbel** : 3 départements, 12 communes, 1000+ quartiers\n" +
                "- **Total** : 11 départements, 44 communes, 1700+ quartiers\n\n" +
                "### Endpoints géographiques :\n" +
                "- `GET /api/geographie/villes` - Liste des villes\n" +
                "- `GET /api/geographie/quartiers/{ville}` - Quartiers d'une ville\n" +
                "- `GET /api/geographie/regions` - Liste des régions\n" +
                "- `GET /api/geographie/recherche?query={texte}` - Recherche géographique\n" +
                "- `POST /api/geographie/valider-coordonnees` - Validation GPS\n\n" +
                "### Validation automatique :\n" +
                "- ✅ Villes existantes vérifiées\n" +
                "- ✅ Quartiers valides confirmés\n" +
                "- ✅ Coordonnées GPS dans les limites Sénégal\n" +
                "- ✅ Messages d'erreur détaillés en français\n\n" +
                "## 🔐 Authentification\n" +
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
                "- **CLIENT**: Accès aux fonctionnalités client (profil, adresses, réservations)\n" +
                "- **AGENT**: Accès aux fonctionnalités agent (gestion clients, réservations)\n" +
                "- **ADMIN**: Accès à tous les endpoints (administration complète)\n\n" +
                "## 📍 Adresses Clients\n" +
                "Gestion complète des adresses de livraison avec validation géographique :\n\n" +
                "- **Ajout d'adresse** : POST /api/clients/adresses (avec validation GPS et quartiers)\n" +
                "- **Liste adresses** : GET /api/clients/adresses\n" +
                "- **Modification** : PUT /api/clients/adresses/{id}\n" +
                "- **Suppression** : DELETE /api/clients/adresses/{id}\n\n" +
                "### Validation automatique :\n" +
                "- 🗺️ **Coordonnées GPS** dans les limites du Sénégal\n" +
                "- 🏘️ **Quartiers** existants dans la ville choisie\n" +
                "- 🏙️ **Villes** reconnues au Sénégal\n" +
                "- 📍 **Reverse geocoding** Nominatim intégré\n\n" +
                "## 🛡️ Sécurité\n" +
                "- Authentification JWT obligatoire pour les endpoints clients\n" +
                "- Validation automatique des données d'entrée\n" +
                "- Protection contre les attaques XSS et injection SQL\n" +
                "- Logs détaillés pour audit et débogage\n")
            .contact(new Contact()
                .name("Support Sett")
                .email("support@sett.com")
                .url("https://www.sett.com"))
            .license(new License()
                .name("Propriétaire")
                .url("https://www.sett.com")));
  }
}
