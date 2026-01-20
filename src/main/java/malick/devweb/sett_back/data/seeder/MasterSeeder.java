package malick.devweb.sett_back.data.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import malick.devweb.sett_back.data.factory.AdresseFactory;
import malick.devweb.sett_back.entity.Adresse;
import malick.devweb.sett_back.entity.Client;
import malick.devweb.sett_back.repository.*;

/**
 * Seeder maître qui orchestre tous les autres seeders dans le bon ordre de
 * dépendances.
 * Ordre d'exécution :
 * 1. Paramètres système
 * 2. Administrateurs
 * 3. Agents
 * 4. Clients (avec adresses)
 * 5. Services (avec options)
 * 6. Réservations (dépend de clients, services, agents)
 * 7. Paiements (dépend de réservations)
 * 8. Entités restantes (notifications, promotions, OTP)
 */
@Component
@ConditionalOnProperty(value = "app.seeding.enabled", havingValue = "true", matchIfMissing = true)
public class MasterSeeder implements CommandLineRunner {

  // Injection de tous les repositories
  private final ParametreRepository parametreRepository;
  private final AdminRepository adminRepository;
  private final AgentRepository agentRepository;
  private final ClientRepository clientRepository;
  private final ServiceRepository serviceRepository;
  private final ReservationRepository reservationRepository;
  private final PaiementRepository paiementRepository;
  private final NotificationRepository notificationRepository;
  private final PromotionRepository promotionRepository;
  private final OTPRepository otpRepository;
  private final RoleUtilisateurRepository roleRepository;
  private final PasswordEncoder passwordEncoder;

  public MasterSeeder(
      ParametreRepository parametreRepository,
      AdminRepository adminRepository,
      AgentRepository agentRepository,
      ClientRepository clientRepository,
      ServiceRepository serviceRepository,
      ReservationRepository reservationRepository,
      PaiementRepository paiementRepository,
      NotificationRepository notificationRepository,
      PromotionRepository promotionRepository,
      OTPRepository otpRepository,
      RoleUtilisateurRepository roleRepository,
      PasswordEncoder passwordEncoder) {
    this.parametreRepository = parametreRepository;
    this.adminRepository = adminRepository;
    this.agentRepository = agentRepository;
    this.clientRepository = clientRepository;
    this.serviceRepository = serviceRepository;
    this.reservationRepository = reservationRepository;
    this.paiementRepository = paiementRepository;
    this.notificationRepository = notificationRepository;
    this.promotionRepository = promotionRepository;
    this.otpRepository = otpRepository;
    this.roleRepository = roleRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public void run(String... args) throws Exception {
    System.out.println("🚀 Démarrage du seeding maître...");

    // 1. Paramètres système (pas de dépendances)
    // if (parametreRepository.count() == 0) {
    // System.out.println("📋 Seeding des paramètres système...");
    // seedParametres();
    // }

    // 2. Administrateurs (pas de dépendances)
    if (adminRepository.count() == 0) {
      System.out.println("👨‍💼 Seeding des administrateurs...");
      seedAdmins();
    }

    // 3. Agents (pas de dépendances)
    // if (agentRepository.count() == 0) {
    // System.out.println("👷 Seeding des agents...");
    // seedAgents();
    // }

    // 4. Clients avec adresses (pas de dépendances)
    // if (clientRepository.count() == 0) {
    // System.out.println("👥 Seeding des clients avec adresses...");
    // seedClients();
    // } else {
    // Toujours créer le client de test si nécessaire
    creerClientTest(clientRepository);
    // }

    // 5. Services avec options (pas de dépendances)
    // if (serviceRepository.count() == 0) {
    // System.out.println("🛠️ Seeding des services avec options...");
    // seedServices();
    // }

    // 6. Réservations (dépend de clients, services, agents)
    // if (reservationRepository.count() == 0) {
    // System.out.println("📅 Seeding des réservations...");
    // seedReservations();
    // }

    // 7. Paiements (dépend de réservations)
    // if (paiementRepository.count() == 0) {
    // System.out.println("💳 Seeding des paiements...");
    // seedPaiements();
    // }

    // 8. Notifications (dépend de clients/réservations)
    // if (notificationRepository.count() == 0) {
    // System.out.println("📢 Seeding des notifications...");
    // seedNotifications();
    // }

    // 9. Promotions (pas de dépendances)
    // if (promotionRepository.count() == 0) {
    // System.out.println("🎉 Seeding des promotions...");
    // seedPromotions();
    // }

    // 10. OTP (dépend de clients)
    // if (otpRepository.count() == 0) {
    // System.out.println("🔐 Seeding des OTP...");
    // seedOTP();
    // }
    System.out.println("✅ Seeding maître terminé");

    System.out.println("📊 Statistiques actuelles :");
    System.out.println("   - Paramètres : " + parametreRepository.count());
    System.out.println("   - Admins : " + adminRepository.count());
    System.out.println("   - Agents : " + agentRepository.count());
    System.out.println("   - Clients : " + clientRepository.count());
    System.out.println("   - Services : " + serviceRepository.count());
    System.out.println("   - Réservations : " + reservationRepository.count());
    System.out.println("   - Paiements : " + paiementRepository.count());
    System.out.println("   - Notifications : " + notificationRepository.count());
    System.out.println("   - Promotions : " + promotionRepository.count());
    System.out.println("   - OTP : " + otpRepository.count());
  }

  private void seedParametres() {
    try {
      new ParametreSeeder(parametreRepository).run();
    } catch (Exception e) {
      System.out.println("   ❌ Erreur lors du seeding des paramètres: " + e.getMessage());
    }
  }

  private void seedAdmins() {
    try {
      new AdminSeeder(adminRepository, roleRepository, passwordEncoder).run();
    } catch (Exception e) {
      System.out.println("   ❌ Erreur lors du seeding des admins: " + e.getMessage());
    }
  }

  private void seedAgents() {
    try {
      new AgentSeeder(agentRepository).run();
    } catch (Exception e) {
      System.out.println("   ❌ Erreur lors du seeding des agents: " + e.getMessage());
    }
  }

  private void seedClients() {
    try {
      new ClientSeeder(clientRepository).run();
    } catch (Exception e) {
      System.out.println("   ❌ Erreur lors du seeding des clients: " + e.getMessage());
    }
  }

  private void seedServices() {
    try {
      new ServiceSeeder(serviceRepository).run();
    } catch (Exception e) {
      System.out.println("   ❌ Erreur lors du seeding des services: " + e.getMessage());
    }
  }

  private void seedReservations() {
    try {
      new ReservationSeeder(reservationRepository, clientRepository, serviceRepository, agentRepository).run();
    } catch (Exception e) {
      System.out.println("   ❌ Erreur lors du seeding des réservations: " + e.getMessage());
    }
  }

  private void seedPaiements() {
    try {
      new PaiementSeeder(paiementRepository, reservationRepository).run();
    } catch (Exception e) {
      System.out.println("   ❌ Erreur lors du seeding des paiements: " + e.getMessage());
    }
  }

  private void seedNotifications() {
    try {
      new NotificationSeeder(notificationRepository, clientRepository).run();
    } catch (Exception e) {
      System.out.println("   ❌ Erreur lors du seeding des notifications: " + e.getMessage());
    }
  }

  private void seedPromotions() {
    try {
      new PromotionSeeder(promotionRepository).run();
    } catch (Exception e) {
      System.out.println("   ❌ Erreur lors du seeding des promotions: " + e.getMessage());
    }
  }

  private void seedOTP() {
    try {
      new OTPSeeder(otpRepository, clientRepository).run();
    } catch (Exception e) {
      System.out.println("   ❌ Erreur lors du seeding des OTP: " + e.getMessage());
    }
  }

  private void creerClientTest(ClientRepository clientRepository) {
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
