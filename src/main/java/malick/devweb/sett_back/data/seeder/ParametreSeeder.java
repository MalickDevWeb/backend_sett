package malick.devweb.sett_back.data.seeder;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import malick.devweb.sett_back.entity.Parametre;
import malick.devweb.sett_back.entity.enums.GroupeParametreEnum;
import malick.devweb.sett_back.entity.enums.TypeParametreEnum;
import malick.devweb.sett_back.repository.ParametreRepository;

@Component
@ConditionalOnProperty(value = "app.seeding.enabled", havingValue = "true", matchIfMissing = true)
public class ParametreSeeder implements CommandLineRunner {

  private final ParametreRepository parametreRepository;

  public ParametreSeeder(ParametreRepository parametreRepository) {
    this.parametreRepository = parametreRepository;
  }

  @Override
  public void run(String... args) throws Exception {
    // Vérifie si la table est vide pour éviter les doublons
    if (parametreRepository.count() == 0) {

      // Paramètres généraux
      Parametre zonesService = new Parametre(
          "zones_service", // clé
          "[\"Dakar\",\"Thiès\",\"Mbour\"]", // valeur
          TypeParametreEnum.LIST, // type
          GroupeParametreEnum.GENERAL, // groupe
          "Zones desservies par l'application" // description
      );

      Parametre horairesOuverture = new Parametre(
          "horaires_ouverture",
          "{\"debut\":\"07:00\",\"fin\":\"19:00\"}",
          TypeParametreEnum.JSON,
          GroupeParametreEnum.RESERVATION,
          "Horaires d'ouverture des services");

      Parametre methodesPaiement = new Parametre(
          "methodes_paiement",
          "[\"ORANGE_MONEY\",\"WAVE\",\"ESPECES\"]",
          TypeParametreEnum.LIST,
          GroupeParametreEnum.PAIEMENT,
          "Méthodes de paiement disponibles");

      // Enregistrement en base
      parametreRepository.saveAll(List.of(zonesService, horairesOuverture, methodesPaiement));

      System.out.println("✅ Paramètres système initialisés avec succès !");
    } else {
      System.out.println("⚠️ Paramètres déjà existants, aucun ajout effectué.");
    }
  }
}
