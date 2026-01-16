package malick.devweb.sett_back.data.factory;

import java.time.LocalDate;
import com.github.javafaker.Faker;
import malick.devweb.sett_back.entity.Client;

public class ClientFactory {

  private static final Faker faker = new Faker(new java.util.Locale("fr")); // français
  private static final String[] prenoms = { "Kharagne", "Habib", "Sokhna", "Rokhi", "Abdoulaye", "Koura", "Jule",
      "Adama" };
  private static final String[] noms = { "Diop", "Sarr", "Ndoye", "Fall", "Diop", "Thiam", "Ba", "Cissé" };

  public static Client creerClientAleatoire() {
    // Nom complet sénégalais
    String nomComplet = prenoms[faker.number().numberBetween(0, prenoms.length)] + " "
        + noms[faker.number().numberBetween(0, noms.length)];

    // Email sénégalais unique (différent des admins)
    String email = nomComplet.replace(" ", ".").toLowerCase() + "@client.sett.sn";

    // Téléphone sénégalais
    String telephone = "+22177" + faker.number().digits(7);

    Client client = new Client(nomComplet, email, telephone);

    // Options diverses
    client.setLanguePreferee(faker.options().option("fr", "en"));
    client.setPreferenceNotifications(faker.bool().bool());
    client.setEstVerifie(faker.bool().bool());
    client.setClientDepuis(LocalDate.now().minusDays(faker.number().numberBetween(0, 365 * 5))); // max 5 ans
    client.setMontantTotalDepense(faker.number().randomDouble(2, 0, 5000));
    client.setNombreReservations(faker.number().numberBetween(0, 20));
    client.setNoteMoyenne(faker.number().randomDouble(1, 1, 5));

    return client;
  }

}
