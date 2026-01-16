package malick.devweb.sett_back.data.factory;

import com.github.javafaker.Faker;
import malick.devweb.sett_back.entity.Adresse;
import malick.devweb.sett_back.entity.Client;

public class AdresseFactory {

  private static final Faker faker = new Faker(new java.util.Locale("fr"));
  private static final String[] villesSenegal = { "Dakar", "Thiès", "Saint-Louis", "Kaolack", "Ziguinchor", "Mbour",
      "Touba", "Diourbel" };
  private static final String[] libelles = { "Maison", "Travail", "Résidence", "Appartement", "Villa" };
  private static final String[] quartiers = { "Plateau", "Grand Dakar", "Parcelles Assainies", "HLM", "Mermoz" };

  public static Adresse creerAdresseAleatoire(Client client) {
    String libelle = libelles[faker.number().numberBetween(0, libelles.length)];
    String ville = villesSenegal[faker.number().numberBetween(0, villesSenegal.length)];
    String quartier = quartiers[faker.number().numberBetween(0, quartiers.length)];
    String rue = faker.address().streetName() + " N°" + faker.number().numberBetween(1, 100);
    String details = faker.lorem().sentence();
    double latitude = 14 + faker.number().randomDouble(6, 0, 1); // approximatif Dakar
    double longitude = -17 + faker.number().randomDouble(6, 0, 1);

    Adresse adresse = new Adresse();
    adresse.setLibelle(libelle);
    adresse.setVille(ville);
    adresse.setQuartier(quartier);
    adresse.setRue(rue);
    adresse.setDetails(details);
    adresse.setLatitude(latitude);
    adresse.setLongitude(longitude);
    adresse.setClient(client);
    adresse.setEstPrincipale(faker.bool().bool());

    return adresse;
  }
}
