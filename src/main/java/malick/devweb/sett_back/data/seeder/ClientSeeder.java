package malick.devweb.sett_back.data.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import malick.devweb.sett_back.data.factory.AdresseFactory;
import malick.devweb.sett_back.data.factory.ClientFactory;
import malick.devweb.sett_back.entity.Adresse;
import malick.devweb.sett_back.entity.Client;
import malick.devweb.sett_back.repository.ClientRepository;

@Component
@ConditionalOnProperty(value = "app.seeding.enabled", havingValue = "true", matchIfMissing = true)
public class ClientSeeder implements CommandLineRunner {

  private final ClientRepository clientRepository;

  public ClientSeeder(ClientRepository clientRepository) {
    this.clientRepository = clientRepository;
  }

  @Override
  public void run(String... args) throws Exception {
    // Créer d'abord un client de test
    creerClientTest();

    int count = 0;

    while (count < 10) {
      Client client = ClientFactory.creerClientAleatoire();

      // Vérifie unicité email / téléphone
      boolean emailExiste = clientRepository.existsByEmail(client.getEmail());
      boolean telExiste = clientRepository.existsByNumeroTelephone(client.getNumeroTelephone());

      if (!emailExiste && !telExiste) {
        clientRepository.save(client);

        // Générer 1 à 3 adresses
        int nbAdresses = 1 + (int) (Math.random() * 3);
        for (int i = 0; i < nbAdresses; i++) {
          Adresse adresse = AdresseFactory.creerAdresseAleatoire(client);

          // Première adresse = principale
          if (i == 0) {
            adresse.setEstPrincipale(true);
          } else {
            adresse.setEstPrincipale(false);
          }

          client.ajouterAdresse(adresse);
        }

        clientRepository.save(client); // Mise à jour avec adresses
        count++;
      } else {
        System.out.println("⚠️ Client déjà existant : " + client.getEmail() + " / " + client.getNumeroTelephone());
      }
    }

    System.out.println("✅ 11 clients uniques insérés dans la base avec adresses !");
  }

  private void creerClientTest() {
    // Vérifier si le client de test existe déjà
    if (clientRepository.existsByEmail("test@example.com")) {
      System.out.println("⚠️ Client de test déjà existant : test@example.com");
      return;
    }

    // Créer le client de test
    Client clientTest = new Client("Test User", "test@example.com", "+221771234567");
    clientTest.setLanguePreferee("fr");
    clientTest.setPreferenceNotifications(true);
    clientTest.setEstVerifie(true);

    clientRepository.save(clientTest);

    // Ajouter une adresse principale
    Adresse adresse = AdresseFactory.creerAdresseAleatoire(clientTest);
    adresse.setEstPrincipale(true);
    clientTest.ajouterAdresse(adresse);

    clientRepository.save(clientTest);

    System.out.println("✅ Client de test créé : test@example.com / +221771234567");
  }
}
