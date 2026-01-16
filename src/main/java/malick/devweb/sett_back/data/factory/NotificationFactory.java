package malick.devweb.sett_back.data.factory;

import com.github.javafaker.Faker;

import malick.devweb.sett_back.entity.Agent;
import malick.devweb.sett_back.entity.Client;
import malick.devweb.sett_back.entity.Notification;
import malick.devweb.sett_back.entity.Reservation;
import malick.devweb.sett_back.entity.enums.PrioriteNotification;
import malick.devweb.sett_back.entity.enums.StatutNotification;
import malick.devweb.sett_back.entity.enums.TypeNotification;

public class NotificationFactory {
  private static final Faker faker = new Faker(new java.util.Locale("fr"));

  public static Notification creerNotificationAleatoire(Client client) {
    return creerNotificationAleatoire(client, null, null);
  }

  public static Notification creerNotificationAleatoire(Client client, Reservation reservation) {
    return creerNotificationAleatoire(client, null, reservation);
  }

  public static Notification creerNotificationAleatoire(Client client, Agent agent, Reservation reservation) {
    TypeNotification type = TypeNotification.values()[faker.number().numberBetween(0, TypeNotification.values().length)];

    String sujet = "Notification Sett Services";
    String contenu = genererContenuAleatoire(client, agent, reservation);

    String destinataireId = client != null ? client.getEmail() : (agent != null ? agent.getEmail() : "unknown@sett.sn");
    String destinataireType = client != null ? "CLIENT" : (agent != null ? "AGENT" : "SYSTEM");

    Notification notification = new Notification(type, destinataireId, destinataireType, sujet, contenu);

    // Lier les relations
    notification.setReservation(reservation);
    notification.setClient(client);
    notification.setAgent(agent);

    // Statut aléatoire
    StatutNotification[] statuts = StatutNotification.values();
    notification.setStatut(statuts[faker.number().numberBetween(0, statuts.length)]);

    // Priorité aléatoire
    PrioriteNotification[] priorites = PrioriteNotification.values();
    notification.setPriorite(priorites[faker.number().numberBetween(0, priorites.length)]);

    // Métadonnées
    notification.setMetadata("{\"source\":\"seeder\",\"created\":\"" + java.time.LocalDateTime.now() + "\"}");

    return notification;
  }

  private static String genererContenuAleatoire(Client client, Agent agent, Reservation reservation) {
    String nomDestinataire = client != null ? client.getNomComplet() :
                           (agent != null ? agent.getNomComplet() : "Utilisateur");

    String[] contenus = {
      "Bonjour " + nomDestinataire + ", vous avez une nouvelle notification de Sett Services.",
      "Bonjour " + nomDestinataire + ", mise à jour concernant votre service.",
      "Bonjour " + nomDestinataire + ", nous avons des informations importantes à vous communiquer.",
      "Bonjour " + nomDestinataire + ", votre service Sett Services évolue.",
      "Bonjour " + nomDestinataire + ", n'oubliez pas vos engagements avec Sett Services."
    };

    return contenus[faker.number().numberBetween(0, contenus.length)];
  }
}
