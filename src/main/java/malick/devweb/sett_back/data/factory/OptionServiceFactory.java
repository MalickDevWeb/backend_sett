package malick.devweb.sett_back.data.factory;

import com.github.javafaker.Faker;

import malick.devweb.sett_back.entity.OptionService;
import malick.devweb.sett_back.entity.Service;

public class OptionServiceFactory {
  private static final Faker faker = new Faker(new java.util.Locale("fr"));

  private static final String[][] optionsParCategorie = {
      // MAISON
      { "desinf", "Désinfection complète", "Désinfection de toutes les surfaces avec produits professionnels" },
      { "moquette", "Lavage moquettes/tapis", "Nettoyage profond des moquettes et tapis" },
      { "vitres-ext", "Vitres extérieures", "Nettoyage des vitres extérieures" },
      { "jardin", "Nettoyage jardin", "Ramassage des déchets et nettoyage du jardin" },
      { "terrasse", "Nettoyage terrasse", "Nettoyage de la terrasse et espaces extérieurs" },

      // VOITURE
      { "interieur", "Nettoyage intérieur complet", "Aspirateur, nettoyage des tissus et plastiques" },
      { "moteur", "Nettoyage moteur", "Dégraissage et nettoyage du compartiment moteur" },
      { "jantes", "Lustrage jantes", "Nettoyage et lustrage des jantes" },
      { "cuir", "Traitement cuir", "Nettoyage et protection des sièges en cuir" },

      // PROFESSIONNEL
      { "archives", "Nettoyage archives", "Dépoussiérage et rangement des archives" },
      { "sanitaires-pro", "Désinfection sanitaires", "Nettoyage approfondi des sanitaires professionnels" },
      { "sols-indus", "Nettoyage sols industriels", "Nettoyage des sols à usage intensif" },

      // EVENEMENT
      { "vaisselle", "Lavage vaisselle", "Nettoyage de toute la vaisselle utilisée" },
      { "dechets", "Ramassage déchets", "Collecte et tri des déchets" },
      { "desodorisant", "Désodorisant professionnel", "Élimination des odeurs persistantes" },

      // AUTRES
      { "pressing", "Service pressing", "Repassage et pliage des vêtements" },
      { "antimite", "Traitement antimite", "Protection contre les mites" },
      { "deshumidificateur", "Déshumidification", "Traitement contre l'humidité" }
  };

  public static OptionService creerOptionServiceAleatoire(Service service) {
    // Sélectionner une option selon la catégorie du service
    String categorie = service.getCategorie();
    String[] optionData = selectionnerOptionSelonCategorie(categorie);

    String identifiant = optionData[0];
    String nom = optionData[1];
    String description = optionData[2];

    // Prix selon la catégorie
    double prix = genererPrixSelonCategorie(categorie);
    Integer dureeAjout = faker.number().numberBetween(15, 120); // 15min à 2h

    OptionService option = new OptionService(identifiant, nom, prix, service);
    option.setDescription(description);
    option.setDureeAjoutMinutes(dureeAjout);
    option.setOrdreAffichage(faker.number().numberBetween(1, 20));
    option.setIcone("icon-" + faker.letterify("?????"));

    return option;
  }

  private static String[] selectionnerOptionSelonCategorie(String categorie) {
    int startIndex, endIndex;

    switch (categorie) {
      case "MAISON":
        startIndex = 0;
        endIndex = 5;
        break;
      case "VOITURE":
        startIndex = 5;
        endIndex = 9;
        break;
      case "PROFESSIONNEL":
        startIndex = 9;
        endIndex = 12;
        break;
      case "EVENEMENT":
        startIndex = 12;
        endIndex = 15;
        break;
      case "AUTRES":
        startIndex = 15;
        endIndex = optionsParCategorie.length;
        break;
      default:
        startIndex = 0;
        endIndex = optionsParCategorie.length;
    }

    int randomIndex = faker.number().numberBetween(startIndex, endIndex);
    return optionsParCategorie[randomIndex];
  }

  private static double genererPrixSelonCategorie(String categorie) {
    switch (categorie) {
      case "MAISON":
        return faker.number().randomDouble(2, 2000, 25000);
      case "VOITURE":
        return faker.number().randomDouble(2, 1000, 15000);
      case "PROFESSIONNEL":
        return faker.number().randomDouble(2, 5000, 50000);
      case "EVENEMENT":
        return faker.number().randomDouble(2, 3000, 30000);
      case "AUTRES":
        return faker.number().randomDouble(2, 500, 10000);
      default:
        return faker.number().randomDouble(2, 1000, 20000);
    }
  }
}
