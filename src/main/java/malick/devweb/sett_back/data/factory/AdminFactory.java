package malick.devweb.sett_back.data.factory;

import com.github.javafaker.Faker;
import malick.devweb.sett_back.entity.Admin;

public class AdminFactory {

  private static final Faker faker = new Faker(new java.util.Locale("fr"));

  private static final String[] prenoms = { "Kharagne", "Habib", "Sokhna", "Rokhi", "Abdoulaye", "Koura", "Jule",
      "Adama" };
  private static final String[] noms = { "Diop", "Sarr", "Ndoye", "Fall", "Thiam", "Ba", "Cissé" };

  public static Admin creerAdminAleatoire() {
    // Nom complet sénégalais
    String nomComplet = prenoms[faker.number().numberBetween(0, prenoms.length)]
        + " " + noms[faker.number().numberBetween(0, noms.length)];

    // Email admin unique
    String email = nomComplet.replace(" ", ".").toLowerCase() + "@admin.sett.sn";

    // Téléphone sénégalais
    String telephone = "+22177" + faker.number().digits(7);

    // Mot de passe aléatoire sécurisé
    String motDePasse = faker.internet().password(8, 16, true, true);

    Admin admin = new Admin(nomComplet, email, motDePasse);
    admin.setNumeroTelephone(telephone);

    // Infos supplémentaires
    admin.setDerniereIpConnexion(faker.internet().ipV4Address());
    admin.setNotificationsActives(faker.bool().bool());
    admin.setEstSuperAdmin(faker.bool().bool());
    admin.setPeutGererAgents(faker.bool().bool());
    admin.setPeutGererClients(faker.bool().bool());
    admin.setPeutGererReservations(faker.bool().bool());
    admin.setPeutGererPaiements(faker.bool().bool());
    admin.setPeutVoirStatistiques(faker.bool().bool());
    admin.setPeutConfigurerSysteme(faker.bool().bool());

    return admin;
  }
}
