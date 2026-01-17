# Mécanisme des Seeders et Factories

## Vue d'ensemble

Le système de données de cette application utilise un mécanisme de **seeders** et **factories** pour peupler la base de données avec des données de test et d'initialisation. Ce système est organisé de manière modulaire et respecte les dépendances entre entités.

## Architecture Générale

```
data/
├── seeder/           # Classes de seeding (population DB)
│   ├── MasterSeeder.java    # Orchestrateur principal
│   ├── AdminSeeder.java     # Seeding des administrateurs
│   ├── ClientSeeder.java    # Seeding des clients
│   ├── AgentSeeder.java     # Seeding des agents
│   └── ...                  # Autres seeders spécialisés
└── factory/          # Classes de génération de données
    ├── AdminFactory.java    # Génération d'admins fictifs
    ├── ClientFactory.java   # Génération de clients fictifs
    ├── AdresseFactory.java  # Génération d'adresses fictives
    └── ...                  # Autres factories
```

## Les Factories

### Rôle et Fonctionnement

Les **factories** sont des classes utilitaires statiques qui génèrent des objets entité avec des données aléatoires réalistes. Elles utilisent la bibliothèque **JavaFaker** pour créer des données cohérentes.

### Exemple : ClientFactory

```java
public class ClientFactory {
    private static final Faker faker = new Faker(new java.util.Locale("fr"));

    public static Client creerClientAleatoire() {
        // Génération d'un nom sénégalais
        String nomComplet = prenoms[faker.number().numberBetween(0, prenoms.length)]
            + " " + noms[faker.number().numberBetween(0, noms.length)];

        // Email unique pour les clients
        String email = nomComplet.replace(" ", ".").toLowerCase() + "@client.sett.sn";

        // Téléphone sénégalais
        String telephone = "+22177" + faker.number().digits(7);

        Client client = new Client(nomComplet, email, telephone);

        // Propriétés aléatoires
        client.setLanguePreferee(faker.options().option("fr", "en"));
        client.setPreferenceNotifications(faker.bool().bool());
        client.setMontantTotalDepense(faker.number().randomDouble(2, 0, 5000));

        return client;
    }
}
```

### Avantages des Factories

1. **Réutilisabilité** : Une factory peut être utilisée partout où des données de test sont nécessaires
2. **Cohérence** : Utilisation de données réalistes (noms sénégalais, formats téléphoniques locaux)
3. **Isolation** : Séparation claire entre logique métier et génération de données
4. **Maintenabilité** : Modification facile des règles de génération

## Les Seeders

### Rôle et Fonctionnement

Les **seeders** sont des composants Spring Boot (`@Component`) qui implémentent `CommandLineRunner`. Ils s'exécutent automatiquement au démarrage de l'application pour peupler la base de données.

### Structure d'un Seeder

```java
@Component
public class ClientSeeder implements CommandLineRunner {

    private final ClientRepository clientRepository;

    @Override
    public void run(String... args) throws Exception {
        int count = 0;

        while (count < 10) {
            Client client = ClientFactory.creerClientAleatoire();

            // Vérification d'unicité
            if (!clientRepository.existsByEmail(client.getEmail())) {
                clientRepository.save(client);
                count++;
            }
        }
    }
}
```

### Gestion de l'Unicité

Chaque seeder vérifie l'unicité des données critiques (email, téléphone) avant insertion :

```java
boolean emailExiste = clientRepository.existsByEmail(client.getEmail());
boolean telExiste = clientRepository.existsByNumeroTelephone(client.getNumeroTelephone());

if (!emailExiste && !telExiste) {
    clientRepository.save(client);
}
```

## Le Master Seeder

### Rôle de l'Orchestrateur

Le `MasterSeeder` coordonne l'exécution de tous les seeders individuels dans le bon ordre de dépendances.

### Ordre d'Exécution

1. **Paramètres système** - Pas de dépendances
2. **Administrateurs** - Pas de dépendances
3. **Agents** - Pas de dépendances
4. **Clients avec adresses** - Pas de dépendances
5. **Services avec options** - Pas de dépendances
6. **Réservations** - Dépend de clients, services, agents
7. **Paiements** - Dépend de réservations
8. **Entités restantes** - Notifications, promotions, OTP

### Contrôle d'Exécution

Chaque seeder vérifie si des données existent déjà :

```java
if (clientRepository.count() == 0) {
    seedClients();
}
```

## Contrôle des Seeders

### Activation/Désactivation

Les seeders peuvent être contrôlés via une propriété de configuration :

```yaml
# Dans application-dev.yml
app:
  seeding:
    enabled: false  # Désactive les seeders en développement
```

### Annotation Conditionnelle

Tous les seeders utilisent la même annotation conditionnelle :

```java
@Component
@ConditionalOnProperty(value = "app.seeding.enabled", havingValue = "true", matchIfMissing = true)
public class ClientSeeder implements CommandLineRunner {
    // ...
}
```

- `havingValue = "true"` : Active seulement si la propriété vaut "true"
- `matchIfMissing = true` : Active par défaut si la propriété n'est pas définie

**Note importante** : Chaque seeder individuel doit avoir cette annotation, pas seulement le MasterSeeder, car Spring Boot traite chaque `@Component` comme un bean séparé.

## Avantages du Système

### 1. **Modularité**
- Chaque entité a son propre seeder et factory
- Facilite l'ajout de nouvelles entités

### 2. **Sécurité**
- Vérification d'unicité évite les doublons
- Pas de ré-insertion si données existent déjà

### 3. **Flexibilité**
- Possibilité de désactiver en développement
- Ordre d'exécution respecté automatiquement

### 4. **Maintenabilité**
- Code bien structuré et documenté
- Utilisation de bibliothèques standard (JavaFaker)

### 5. **Performance**
- Génération de données réalistes
- Gestion optimisée des relations entre entités

## Utilisation en Développement

### Activation des Seeders
```yaml
app:
  seeding:
    enabled: true
```

### Désactivation (par défaut en dev)
```yaml
app:
  seeding:
    enabled: false
```

### Exécution Manuelle
Les seeders s'exécutent automatiquement au démarrage. Pour les relancer :
1. Vider la base de données
2. Redémarrer l'application avec `enabled: true`

## Bonnes Pratiques

1. **Toujours vérifier l'unicité** avant insertion
2. **Respecter l'ordre des dépendances** dans MasterSeeder
3. **Utiliser des données réalistes** dans les factories
4. **Documenter les règles métier** dans les commentaires
5. **Tester les seeders** après modification

Ce système assure une initialisation fiable et cohérente de la base de données pour les environnements de développement et de test.
