# Configuration Swagger/OpenAPI

## Vue d'ensemble

Ce document détaille la configuration complète de Swagger/OpenAPI dans l'application Sett Backend, utilisant SpringDoc OpenAPI pour générer une documentation interactive des API REST.

## Architecture des fichiers

```
sett_back/
├── src/main/java/malick/devweb/sett_back/
│   ├── core/config/openApi/
│   │   └── OpenApiConfig.java          # Configuration principale OpenAPI
│   ├── security/
│   │   └── SecurityConfig.java         # Configuration sécurité (autorisation Swagger)
│   └── documentations/
│       └── configurationSwagger.md     # Ce document
├── src/main/resources/
│   ├── application.yml                 # Configuration Spring Boot
│   └── application-dev.yml            # Configuration développement
└── pom.xml                             # Dépendances Maven
```

## Configuration OpenAPI (OpenApiConfig.java)

### Classe principale

```java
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
```

### Éléments configurés

#### 1. Schéma de sécurité JWT

- **Type** : HTTP Bearer
- **Format** : JWT
- **Description** : Guide d'utilisation du token

#### 2. Informations API

- **Titre** : Sett Backend API
- **Version** : 1.0.0
- **Description détaillée** : Inclut guide complet d'authentification

#### 3. Contact et licence

- **Support** : support@sett.com
- **Site web** : https://www.sett.com

## Configuration de sécurité (SecurityConfig.java)

### Autorisation des routes Swagger

```java
.authorizeHttpRequests(authz -> authz
    // Routes publiques
    .requestMatchers("/api/auth/**").permitAll()
    .requestMatchers("/api/health").permitAll()
    .requestMatchers("/swagger-ui.html", "/swagger-ui/", "/swagger-ui/**",
        "/v3/api-docs", "/v3/api-docs/**", "/webjars/**")
    .permitAll()  // <-- Routes Swagger autorisées sans authentification
    .requestMatchers("/h2-console/**").permitAll()
    // ... autres configurations
```

### Routes Swagger autorisées

| Route              | Description                          |
| ------------------ | ------------------------------------ |
| `/swagger-ui.html` | Page principale Swagger UI           |
| `/swagger-ui/`     | Interface utilisateur Swagger        |
| `/swagger-ui/**`   | Toutes les ressources Swagger UI     |
| `/v3/api-docs`     | Spécification OpenAPI JSON           |
| `/v3/api-docs/**`  | Toutes les spécifications API        |
| `/webjars/**`      | Ressources statiques (CSS, JS, etc.) |

## Dépendance Maven (pom.xml)

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.5.0</version>
</dependency>
```

Cette dépendance inclut :

- SpringDoc OpenAPI Core
- Swagger UI
- Support Spring WebMVC

## Configuration Spring Boot

### application.yml (principal)

```yaml
spring:
  profiles:
    active: dev
  application:
    name: sett_back

server:
  port: 8090 # Port par défaut
```

### application-dev.yml (développement)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}
    username: ${DB_USER}
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: none
      show-sql: true
  devtools:
    restart:
      enabled: false
  security:
    jwt:
      secret: VotreCleSecreteSuperSecure1234567890!@#$%^&*()
      expiration-ms: 86400000
      refresh-expiration-ms: 604800000

server:
  port: 8099 # Port développement

app:
  seeding:
    enabled: false

logging:
  level:
    root: INFO
    malick.devweb.sett_back: DEBUG
    org.springframework.security: DEBUG
    org.springframework.web: DEBUG
```

## URLs d'accès

### Environnement de développement

- **URL de base** : `http://localhost:8099`
- **Swagger UI** : `http://localhost:8099/swagger-ui.html`
- **API Docs JSON** : `http://localhost:8099/v3/api-docs`
- **API Docs YAML** : `http://localhost:8099/v3/api-docs.yaml`

### Environnement de production

- **URL de base** : `http://localhost:8090` (ou domaine configuré)
- **Swagger UI** : `http://localhost:8090/swagger-ui.html`

## Fonctionnalités Swagger

### Interface utilisateur

- ✅ Documentation interactive
- ✅ Test des endpoints directement
- ✅ Authentification JWT intégrée
- ✅ Exemples de requêtes/réponses
- ✅ Validation des paramètres

### Sécurité

- ✅ Accès public aux docs (pas d'authentification requise)
- ✅ Configuration JWT pour tester les endpoints protégés
- ✅ Support des rôles utilisateur

### Personnalisation

- ✅ Description détaillée de l'API
- ✅ Guide d'authentification intégré
- ✅ Informations de contact
- ✅ Licence et conditions d'utilisation

## Annotations utilisées

### Dans les contrôleurs

```java
@RestController
@RequestMapping("/api/clients")
@Tag(name = "Clients", description = "Gestion des clients")
public class ControleurClient {

    @GetMapping
    @Operation(summary = "Lister les clients", description = "Retourne la liste paginée des clients")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès"),
        @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    public ResponseEntity<?> listerClients() {
        // ...
    }
}
```

### Types d'annotations communes

| Annotation      | Usage                          |
| --------------- | ------------------------------ |
| `@Tag`          | Grouper les endpoints          |
| `@Operation`    | Décrire une opération          |
| `@ApiResponses` | Définir les réponses possibles |
| `@Parameter`    | Décrire un paramètre           |
| `@Schema`       | Définir le schéma d'un objet   |

## Configuration avancée (optionnelle)

### Personnalisation des paths

```yaml
# Dans application.yml
springdoc:
  api-docs:
    path: /api-docs
  swagger-ui:
    path: /swagger-ui
    operationsSorter: method
    tagsSorter: alpha
```

### Groupes d'API

```java
@Bean
public GroupedOpenApi adminApi() {
    return GroupedOpenApi.builder()
        .group("admin")
        .pathsToMatch("/api/admin/**")
        .build();
}
```

## Dépannage

### Problèmes courants

#### 1. Swagger UI ne se charge pas

- Vérifier que la dépendance Maven est présente
- Vérifier les routes autorisées dans SecurityConfig
- Vérifier les logs pour les erreurs SpringDoc

#### 2. Authentification JWT ne fonctionne pas

- Vérifier la configuration du schéma de sécurité dans OpenApiConfig
- S'assurer que le token est au format `Bearer <token>`

#### 3. Endpoints non visibles

- Vérifier les annotations `@Tag` et `@Operation`
- Vérifier que les contrôleurs sont scannés par Spring

### Logs utiles

```yaml
logging:
  level:
    org.springdoc: DEBUG # Logs SpringDoc détaillés
    org.springframework.security: DEBUG # Logs sécurité
```

## Bonnes pratiques

1. **Maintenir la documentation à jour** : Mettre à jour les descriptions lors des changements d'API
2. **Utiliser des exemples concrets** : Fournir des exemples de requêtes/réponses
3. **Grouper logiquement les endpoints** : Utiliser `@Tag` pour organiser l'interface
4. **Documenter la sécurité** : Expliquer clairement les exigences d'authentification
5. **Tester régulièrement** : Vérifier que Swagger reflète l'état actuel de l'API

## Migration depuis Swagger 2

Si migration depuis Swagger 2 :

- Remplacer `springfox` par `springdoc-openapi`
- Changer les annotations `@Api*` vers `@Operation`, `@ApiResponses`, etc.
- Adapter la configuration de sécurité
- Mettre à jour les URLs d'accès

Cette configuration fournit une documentation complète, interactive et sécurisée pour l'API Sett Backend.
