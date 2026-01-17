package malick.devweb.sett_back.data.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import malick.devweb.sett_back.data.factory.NotificationFactory;
import malick.devweb.sett_back.entity.Client;
import malick.devweb.sett_back.entity.Notification;
import malick.devweb.sett_back.repository.ClientRepository;
import malick.devweb.sett_back.repository.NotificationRepository;

import java.util.List;

@Component
@ConditionalOnProperty(value = "app.seeding.enabled", havingValue = "true", matchIfMissing = true)
public class NotificationSeeder implements CommandLineRunner {

  private final NotificationRepository notificationRepository;
  private final ClientRepository clientRepository;

  public NotificationSeeder(NotificationRepository notificationRepository, ClientRepository clientRepository) {
    this.notificationRepository = notificationRepository;
    this.clientRepository = clientRepository;
  }

  @Override
  public void run(String... args) throws Exception {
    if (notificationRepository.count() > 0) {
      System.out.println("⚠️ Notifications déjà existantes, aucun ajout effectué.");
      return;
    }

    List<Client> clients = clientRepository.findAll();

    if (clients.isEmpty()) {
      System.out.println("⚠️ Pas de clients pour créer des notifications.");
      return;
    }

    int nombreNotifications = 0;
    for (Client client : clients) {
      // 2-5 notifications par client
      int nbNotifs = 2 + (int) (Math.random() * 4);
      for (int i = 0; i < nbNotifs; i++) {
        Notification notification = NotificationFactory.creerNotificationAleatoire(client);
        notificationRepository.save(notification);
        nombreNotifications++;
      }
    }

    System.out.println("✅ " + nombreNotifications + " notifications créées pour les clients !");
  }
}
