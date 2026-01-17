# Service de Notification - Architecture Modulaire

## Vue d'ensemble

Le système de notification de Sett Backend utilise une architecture modulaire basée sur des interfaces Spring Boot, permettant de changer facilement de fournisseur de services (SMS, Email) sans modifier le code métier.

## Architecture

```
src/main/java/malick/devweb/sett_back/
├── core/interfaces/
│   └── EnvoiNotification.java          # Interface principale
├── service/
│   ├── ServiceNotificationConsole.java # Implémentation console (dev)
│   └── ServiceNotificationOrange.java  # Implémentation Orange Money
├── listeners/
│   └── EcouteurEnvoiOtp.java           # Utilise l'interface injectée
└── evens/
    └── EvenementOtpEnvoye.java         # Événement déclencheur
```

## Interface EnvoiNotification

### Définition

```java
public interface EnvoiNotification {
    boolean envoyerSMS(String numeroTelephone, String message);
    boolean envoyerEmail(String email, String sujet, String contenu);
    boolean estOperationnel();
    String getNomFournisseur();
}
```

### Responsabilités

- **Découplage** : Sépare l'interface des implémentations
- **Testabilité** : Facilite les tests unitaires et d'intégration
- **Extensibilité** : Permet d'ajouter de nouveaux fournisseurs facilement

## Implémentations

### 1. ServiceNotificationConsole (Développement)

**Utilisation** : Environnements de développement et tests
**Configuration** : `app.notification.provider: console`

**Fonctionnalités** :
- ✅ Logs détaillés des envois simulés
- ✅ Masquage des données sensibles dans les logs
- ✅ Toujours opérationnel (pas de dépendances externes)
- ✅ Support SMS et Email

**Avantages** :
- Pas de coût pour les tests
- Pas de dépendances externes
- Logs complets pour le debugging

### 2. ServiceNotificationOrange (Production)

**Utilisation** : Environnements de production
**Configuration** : `app.notification.provider: orange`

**Configuration requise** :
```yaml
app:
  notification:
    orange:
      api-key: ${ORANGE_API_KEY}
      api-url: https://api.orange.com
      sender-name: SETT
```

**Fonctionnalités** :
- ✅ Intégration API Orange Money pour SMS
- ✅ Fallback vers console pour les emails
- ✅ Gestion d'erreurs et retry
- ✅ Validation des paramètres

## Configuration Spring Boot

### application-dev.yml

```yaml
app:
  notification:
    provider: console  # Utilise l'implémentation console
    orange:
      api-key: test_key
      api-url: https://api.orange.com
      sender-name: SETT
```

### application-prod.yml

```yaml
app:
  notification:
    provider: orange  # Utilise l'implémentation Orange
    orange:
      api-key: ${ORANGE_API_KEY}  # Variable d'environnement
      api-url: https://api.orange.com
      sender-name: SETT
```

## Utilisation dans le Code

### Injection de Dépendances

```java
@Component
public class EcouteurEnvoiOtp {

    @Autowired
    private EnvoiNotification serviceNotification;  // Interface injectée

    @EventListener
    public void onOtpEnvoye(EvenementOtpEnvoye event) {
        // Utilise l'implémentation configurée (console ou orange)
        if (event.isEmail()) {
            serviceNotification.envoyerEmail(event.getDestinataire(), sujet, message);
        } else {
            serviceNotification.envoyerSMS(event.getDestinataire(), message);
        }
    }
}
```

### Avantages de l'approche

1. **Découplage** : Le code métier ne dépend pas d'un fournisseur spécifique
2. **Testabilité** : Injection facile de mocks pour les tests
3. **Flexibilité** : Changement de fournisseur sans modifier le code
4. **Maintenabilité** : Interface claire et contractuelle

## Événements et Listeners

### EvenementOtpEnvoye

```java
@Data
public class EvenementOtpEnvoye {
    private String destinataire;
    private String codeOtp;
    private String typeOtp;  // INSCRIPTION, CONNEXION, etc.
    private boolean isEmail;
}
```

### Publication d'événements

```java
// Dans ServiceAuthentification.java
@Autowired
private ApplicationEventPublisher eventPublisher;

public String initialiserAuthentification(RequeteInitAuthentification requete) {
    // Logique métier...

    // Publication de l'événement
    eventPublisher.publishEvent(new EvenementOtpEnvoye(
        numeroTelephone, codeOtp, "INSCRIPTION"
    ));

    return "OTP envoyé";
}
```

## Messages OTP

### Templates par défaut

Le système prépare automatiquement les messages selon le type d'OTP :

- **INSCRIPTION** : "Bienvenue sur Sett Services ! Votre code est : XXX"
- **CONNEXION** : "Sett Services - Connexion. Votre code est : XXX"
- **REINITIALISATION** : "Réinitialisation. Votre code est : XXX"

### Personnalisation

Les messages peuvent être personnalisés dans les implémentations ou via configuration.

## Sécurité et Logging

### Masquage des données sensibles

Toutes les implémentations masquent automatiquement :
- **Emails** : `user@domain.com` → `us***@domain.com`
- **Téléphones** : `+221771234567` → `+22177***567`

### Logs structurés

```
📤 Envoi d'OTP - Type: INSCRIPTION, Destinataire: +22177***567, Via: SMS, Service: Console (Développement)
📱 [CONSOLE SMS] Envoi simulé vers: +22177***567
📱 [CONSOLE SMS] Message: Bienvenue sur Sett Services ! Votre code de vérification est : 123456
📱 [CONSOLE SMS] Status: ✅ Simulé avec succès
✅ OTP envoyé avec succès
```

## Ajout d'un Nouveau Fournisseur

### Étapes

1. **Créer l'implémentation** :
```java
@Service
@ConditionalOnProperty(value = "app.notification.provider", havingValue = "nouveau")
public class ServiceNotificationNouveau implements EnvoiNotification {
    // Implémentation spécifique
}
```

2. **Ajouter la configuration** :
```yaml
app:
  notification:
    provider: nouveau
    nouveau:
      api-key: ${NOUVEAU_API_KEY}
      # ... autres paramètres
```

3. **Redémarrer l'application**

### Exemples de fournisseurs possibles

- **Twilio** : Service SMS international
- **SendGrid/Mailgun** : Services email
- **AWS SNS** : Service de notification AWS
- **Firebase** : Push notifications

## Tests

### Tests unitaires

```java
@SpringBootTest
public class ServiceNotificationTest {

    @Autowired
    private EnvoiNotification serviceNotification;

    @Test
    public void testEnvoiSMS() {
        // Test avec l'implémentation configurée
        boolean result = serviceNotification.envoyerSMS("+221771234567", "Test");
        assertTrue(result);
    }
}
```

### Tests d'intégration

```java
@Test
@ConditionalOnProperty(value = "app.notification.provider", havingValue = "console")
public void testEnvoiOtpComplet() {
    // Test du flow complet avec l'implémentation console
}
```

## Monitoring et Métriques

### Métriques Spring Boot

Le système peut être étendu avec des métriques :

```java
@Timed("notification.sms")
public boolean envoyerSMS(String numeroTelephone, String message) {
    // Implémentation avec métriques
}
```

### Logs d'audit

Tous les envois sont tracés avec :
- Timestamp
- Type d'envoi (SMS/Email)
- Destinataire masqué
- Statut (succès/échec)
- Fournisseur utilisé

## Migration entre fournisseurs

### Processus

1. **Tester la nouvelle implémentation** en développement
2. **Déployer en production** avec feature flag
3. **Migrer progressivement** les utilisateurs
4. **Désactiver l'ancien fournisseur**

### Configuration de feature flag

```yaml
app:
  notification:
    primary: orange      # Fournisseur principal
    fallback: console    # Fournisseur de secours
    migration:
      enabled: true      # Activer la migration
```

## Bonnes pratiques

### Développement
- ✅ Utiliser l'implémentation console pour les tests
- ✅ Masquer toujours les données sensibles dans les logs
- ✅ Implémenter des timeouts pour les appels API
- ✅ Gérer les erreurs gracefully

### Production
- ✅ Configurer les clés API via variables d'environnement
- ✅ Monitorer les taux de succès/échec
- ✅ Implémenter des retry mechanisms
- ✅ Avoir un fournisseur de fallback

### Maintenance
- ✅ Documenter les APIs des fournisseurs
- ✅ Versionner les changements d'interface
- ✅ Tester régulièrement les intégrations
- ✅ Prévoir des quotas et limites

Cette architecture modulaire garantit la flexibilité et la maintenabilité du système de notification tout en permettant une évolution facile vers de nouveaux fournisseurs de services.
