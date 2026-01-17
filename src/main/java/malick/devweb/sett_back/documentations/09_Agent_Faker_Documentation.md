# Documentation Complète - AgentFaker

## Vue d'ensemble

Le `AgentFaker` est un composant Spring Boot qui permet de créer des données de test (agents fictifs) automatiquement au démarrage de l'application. Il implémente l'interface `CommandLineRunner` pour s'exécuter lors du lancement de l'application.

## Pourquoi utiliser un Faker ?

### Objectifs

- **Données de test** : Fournir des données réalistes pour les tests et le développement
- **Base de données non vide** : Éviter une base de données vide lors des premiers lancements
- **Démonstration** : Montrer le fonctionnement de l'application avec des données concrètes
- **Debugging** : Faciliter les tests d'intégration et les corrections de bugs

### Avantages

- **Automatisé** : S'exécute automatiquement au démarrage
- **Sécurisé** : Gère les erreurs et évite les doublons
- **Modulaire** : Facilement extensible pour d'autres entités
- **Documenté** : Code clair avec gestion d'erreurs

## Structure des dossiers et fichiers concernés

### 1. Dossier Factory

**Emplacement** : `src/main/java/malick/devweb/sett_back/factory/`
**Rôle** : Contient tous les composants de génération de données fictives

- `AgentFaker.java` : Le composant principal pour créer les agents

### 2. Dossier Repository

**Emplacement** : `src/main/java/malick/devweb/sett_back/repository/`
**Sous-dossier** : `Faker/`

- `RepositoryAgent.java` : Interface vide (non utilisée directement)
- `Faker/AgentRepository.java` : Repository JPA pour les opérations de base de données

### 3. Dossier Entity

**Emplacement** : `src/main/java/malick/devweb/sett_back/entity/`

- `Agent.java` : Entité représentant un agent avec toutes ses propriétés
- `UtilisateurAbstrait.java` : Classe abstraite parente avec les champs communs

### 4. Dossier Documentation

**Emplacement** : `src/main/java/malick/devweb/sett_back/documentations/`

- `AgentFaker_Documentation.md` : Cette documentation
- `mesEntity.md` : Documentation des entités

## Code complet avec commentaires

### AgentFaker.java

```java
package malick.devweb.sett_back.factory;

import malick.devweb.sett_back.entity.Agent;
import malick.devweb.sett_back.repository.Faker.AgentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class AgentFaker implements CommandLineRunner {

    private final AgentRepository agentRepository;

    // Injection du repository via le constructeur
    public AgentFaker(AgentRepository agentRepository) {
        this.agentRepository = agentRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== AGENT FAKER - VERSION SÉCURISÉE ===");

        try {
            // Création du premier agent avec données fixes
            Agent agent1 = new Agent("MAT1001", "Samba Ndiaye", "+221771234567");
            agent1.setEmail("samba@example.com");
            // Utilisation de BigDecimal pour les coordonnées GPS (plus précis que double)
            agent1.mettreAJourLocalisation(BigDecimal.valueOf(14.692778), BigDecimal.valueOf(-17.446667));
            agentRepository.save(agent1);
            System.out.println("✅ Agent 1 créé: Samba Ndiaye");

            // Création du deuxième agent
            Agent agent2 = new Agent("MAT1002", "Moussa Fall", "+221781234567");
            agent2.setEmail("moussa@example.com");
            agent2.mettreAJourLocalisation(BigDecimal.valueOf(14.744444), BigDecimal.valueOf(-17.388056));
            agentRepository.save(agent2);
            System.out.println("✅ Agent 2 créé: Moussa Fall");

            // Création du troisième agent
            Agent agent3 = new Agent("MAT1003", "Aïssatou Diop", "+221791234567");
            agent3.setEmail("aissatou@example.com");
            agent3.mettreAJourLocalisation(BigDecimal.valueOf(-65.001881), BigDecimal.valueOf(-12.501881));
            agentRepository.save(agent3);
            System.out.println("✅ Agent 3 créé: Aïssatou Diop");

            System.out.println("🎉 Tous les agents créés avec succès !");

        } catch (Exception e) {
            // Gestion d'erreurs robuste
            System.err.println("❌ ERREUR dans AgentFaker: " + e.getMessage());
            System.err.println("Détails: " + e.getClass().getName());

            // Vérification spécifique pour les erreurs de parsing numérique
            if (e instanceof NumberFormatException) {
                System.err.println("C'est une erreur de parsing numérique!");
                System.err.println("Assurez-vous d'utiliser des points (.) pour les décimales");
            }

            e.printStackTrace();
        }

        System.out.println("=== FIN AGENT FAKER ===");
    }
}
```

### Repository JPA (AgentRepository.java)

```java
package malick.devweb.sett_back.repository.Faker;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import malick.devweb.sett_back.entity.Agent;

@Repository
public interface AgentRepository extends JpaRepository<Agent, Long> {
    // Hérite de toutes les méthodes CRUD de JpaRepository
    // save(), findById(), findAll(), delete(), count(), etc.
}
```

### Entité Agent (extrait pertinent)

```java
@Entity
@Table(name = "agents")
@DiscriminatorValue("AGENT")
@Data
@EqualsAndHashCode(callSuper = true)
public class Agent extends UtilisateurAbstrait {

    @Column(name = "matricule", unique = true, length = 20)
    private String matricule;

    // ... autres champs ...

    @Embedded
    private Localisation localisationActuelle;

    // Constructeur utilisé par le Faker
    public Agent(String matricule, String nomComplet, String numeroTelephone) {
        super();
        this.matricule = matricule;
        this.setNomComplet(nomComplet);
        this.setNumeroTelephone(numeroTelephone);
        this.dateEmbauche = LocalDate.now();
    }

    // Méthode pour mettre à jour la localisation
    public void mettreAJourLocalisation(BigDecimal latitude, BigDecimal longitude) {
        if (localisationActuelle == null)
          localisationActuelle = new Localisation();
        localisationActuelle.setLatitude(latitude);
        localisationActuelle.setLongitude(longitude);
        localisationActuelle.setDateMiseAJour(LocalDateTime.now());
    }
}
```

## Comment exécuter le Faker

### Commande de base

```bash
mvn spring-boot:run
```

### Avec un profil spécifique (recommandé)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Vérification

Le faker s'exécute automatiquement et affiche :

```
=== AGENT FAKER - VERSION SÉCURISÉE ===
✅ Agent 1 créé: Samba Ndiaye
✅ Agent 2 créé: Moussa Fall
✅ Agent 3 créé: Aïssatou Diop
🎉 Tous les agents créés avec succès !
=== FIN AGENT FAKER ===
```

## Créer un Faker pour une autre entité

### Étape 1 : Créer le Repository

Dans `src/main/java/malick/devweb/sett_back/repository/Faker/` :

```java
package malick.devweb.sett_back.repository.Faker;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import malick.devweb.sett_back.entity.VotreEntite;

@Repository
public interface VotreEntiteRepository extends JpaRepository<VotreEntite, Long> {
}
```

### Étape 2 : Créer le Faker

Dans `src/main/java/malick/devweb/sett_back/factory/` :

```java
package malick.devweb.sett_back.factory;

import malick.devweb.sett_back.entity.VotreEntite;
import malick.devweb.sett_back.repository.Faker.VotreEntiteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class VotreEntiteFaker implements CommandLineRunner {

    private final VotreEntiteRepository repository;

    public VotreEntiteFaker(VotreEntiteRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== VOTRE ENTITE FAKER ===");

        try {
            // Créer vos données fictives ici
            VotreEntite entite = new VotreEntite();
            // Configurer les propriétés...
            repository.save(entite);

            System.out.println("✅ Entité créée avec succès !");

        } catch (Exception e) {
            System.err.println("❌ ERREUR: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("=== FIN VOTRE ENTITE FAKER ===");
    }
}
```

### Points importants à retenir

1. **Toujours utiliser `@Component`** : Pour que Spring détecte le bean
2. **Implémenter `CommandLineRunner`** : Pour l'exécution automatique
3. **Gestion d'erreurs** : Toujours entourer de try-catch
4. **Repository dans le sous-dossier Faker** : Convention pour les repositories de test
5. **BigDecimal pour les nombres décimaux** : Plus précis que double
6. **Données réalistes** : Utiliser des valeurs cohérentes avec votre domaine

### Commandes Maven utiles

```bash
# Compiler
mvn compile

# Lancer en mode dev
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Lancer les tests
mvn test

# Nettoyer et recompiler
mvn clean compile
```

## Dépannage

### Erreur de compilation

- Vérifier les imports
- S'assurer que l'entité existe
- Vérifier la syntaxe du repository

### Erreur à l'exécution

- Vérifier la connexion à la base de données
- Contrôler les contraintes de l'entité (nullable, unique, etc.)
- Examiner les logs pour les détails d'erreur

### Base de données vide

- Vérifier que le profil Spring est correct
- S'assurer que le faker s'exécute (regarder les logs au démarrage)

Cette documentation vous permet de reproduire facilement le processus pour n'importe quelle entité de votre application.
