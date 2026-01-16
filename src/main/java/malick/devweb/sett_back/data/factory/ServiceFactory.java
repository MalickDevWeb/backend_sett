package malick.devweb.sett_back.data.factory;

import com.github.javafaker.Faker;

import malick.devweb.sett_back.entity.Service;

public class ServiceFactory {
  private static final Faker faker = new Faker(new java.util.Locale("fr"));

  private static final String[] categories = {
      "MAISON", "VOITURE", "PROFESSIONNEL", "EVENEMENT", "AUTRES"
  };

  private static final String[] titresMaison = {
      "Nettoyage Maison - Studio", "Nettoyage Maison - Appartement 2 pièces",
      "Nettoyage Maison - Appartement 3 pièces", "Nettoyage Maison - Maison 4 pièces",
      "Nettoyage Maison - Grande Maison", "Nettoyage Après Déménagement",
      "Nettoyage Bureau - Petit", "Nettoyage Bureau - Moyen", "Nettoyage Bureau - Grand"
  };

  private static final String[] titresVoiture = {
      "Lavage Voiture - Citadine", "Lavage Voiture - Berline", "Lavage Voiture - SUV",
      "Lavage Voiture - 4x4", "Nettoyage Intérieur Complet", "Lustrage Carrosserie"
  };

  private static final String[] titresProfessionnel = {
      "Nettoyage Bureau Standard", "Nettoyage Commerce", "Nettoyage Restaurant",
      "Nettoyage Hôtel", "Nettoyage Ecole", "Nettoyage Clinique"
  };

  private static final String[] titresEvenement = {
      "Nettoyage Après Fête", "Nettoyage Après Mariage", "Nettoyage Après Baptême",
      "Nettoyage Après Anniversaire", "Nettoyage Salle de Conférence"
  };

  private static final String[] titresAutres = {
      "Nettoyage Chaussures", "Nettoyage Vêtements", "Nettoyage Mobilier",
      "Désinfection Complète", "Nettoyage Vitrines"
  };

  private static final String[] etiquettes = {
      "populaire", "recommandé", "nouveau", "promo", "premium", "express", "écologique"
  };

  public static Service creerServiceAleatoire() {
    String categorie = categories[faker.number().numberBetween(0, categories.length)];

    String titre = genererTitreSelonCategorie(categorie);
    String description = genererDescriptionSelonCategorie(categorie);
    double prixBase = genererPrixSelonCategorie(categorie);
    int dureeMinutes = genererDureeSelonCategorie(categorie);

    Service service = new Service(titre, categorie, description, prixBase, dureeMinutes);

    // Ajouter des images
    int nbImages = faker.number().numberBetween(1, 4);
    for (int i = 0; i < nbImages; i++) {
      service.ajouterImage("https://images.sett.sn/services/" + faker.number().digits(8) + ".jpg");
    }

    // Ajouter des étiquettes
    int nbEtiquettes = faker.number().numberBetween(1, 3);
    for (int i = 0; i < nbEtiquettes; i++) {
      service.ajouterEtiquette(etiquettes[faker.number().numberBetween(0, etiquettes.length)]);
    }

    // Propriétés supplémentaires
    service.setEstPopulaire(faker.bool().bool());
    service.setOrdreAffichage(faker.number().numberBetween(1, 100));
    service.setConditionsSpecifiques(faker.lorem().sentence());
    service.setEquipementFourni(faker.lorem().sentence());
    service.setPreparationRequise(faker.lorem().sentence());
    service.setCreateurId("admin-" + faker.number().digits(4));

    return service;
  }

  private static String genererTitreSelonCategorie(String categorie) {
    switch (categorie) {
      case "MAISON":
        return titresMaison[faker.number().numberBetween(0, titresMaison.length)];
      case "VOITURE":
        return titresVoiture[faker.number().numberBetween(0, titresVoiture.length)];
      case "PROFESSIONNEL":
        return titresProfessionnel[faker.number().numberBetween(0, titresProfessionnel.length)];
      case "EVENEMENT":
        return titresEvenement[faker.number().numberBetween(0, titresEvenement.length)];
      case "AUTRES":
        return titresAutres[faker.number().numberBetween(0, titresAutres.length)];
      default:
        return faker.company().buzzword() + " Service";
    }
  }

  private static String genererDescriptionSelonCategorie(String categorie) {
    String baseDesc = "";
    switch (categorie) {
      case "MAISON":
        baseDesc = "Service professionnel de nettoyage complet pour votre domicile. ";
        break;
      case "VOITURE":
        baseDesc = "Service de lavage et nettoyage automobile de qualité supérieure. ";
        break;
      case "PROFESSIONNEL":
        baseDesc = "Solution de nettoyage adaptée aux espaces professionnels. ";
        break;
      case "EVENEMENT":
        baseDesc = "Remise en état complète après vos événements spéciaux. ";
        break;
      case "AUTRES":
        baseDesc = "Service spécialisé pour vos besoins spécifiques. ";
        break;
    }
    return baseDesc + faker.lorem().paragraph();
  }

  private static double genererPrixSelonCategorie(String categorie) {
    switch (categorie) {
      case "MAISON":
        return faker.number().randomDouble(2, 15000, 150000);
      case "VOITURE":
        return faker.number().randomDouble(2, 3000, 25000);
      case "PROFESSIONNEL":
        return faker.number().randomDouble(2, 25000, 200000);
      case "EVENEMENT":
        return faker.number().randomDouble(2, 30000, 300000);
      case "AUTRES":
        return faker.number().randomDouble(2, 1000, 50000);
      default:
        return faker.number().randomDouble(2, 5000, 100000);
    }
  }

  private static int genererDureeSelonCategorie(String categorie) {
    switch (categorie) {
      case "MAISON":
        return faker.number().numberBetween(60, 480); // 1h à 8h
      case "VOITURE":
        return faker.number().numberBetween(30, 120); // 30min à 2h
      case "PROFESSIONNEL":
        return faker.number().numberBetween(120, 600); // 2h à 10h
      case "EVENEMENT":
        return faker.number().numberBetween(180, 720); // 3h à 12h
      case "AUTRES":
        return faker.number().numberBetween(15, 240); // 15min à 4h
      default:
        return faker.number().numberBetween(30, 300);
    }
  }
}
