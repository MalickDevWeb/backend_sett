package malick.devweb.sett_back.data.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import malick.devweb.sett_back.data.factory.ReservationFactory;
import malick.devweb.sett_back.entity.Agent;
import malick.devweb.sett_back.entity.Client;
import malick.devweb.sett_back.entity.Reservation;
import malick.devweb.sett_back.entity.Service;
import malick.devweb.sett_back.repository.AgentRepository;
import malick.devweb.sett_back.repository.ClientRepository;
import malick.devweb.sett_back.repository.ReservationRepository;
import malick.devweb.sett_back.repository.ServiceRepository;

import java.util.List;

@Component
@ConditionalOnProperty(value = "app.seeding.enabled", havingValue = "true", matchIfMissing = true)
public class ReservationSeeder implements CommandLineRunner {

  private final ReservationRepository reservationRepository;
  private final ClientRepository clientRepository;
  private final ServiceRepository serviceRepository;
  private final AgentRepository agentRepository;

  public ReservationSeeder(ReservationRepository reservationRepository,
      ClientRepository clientRepository,
      ServiceRepository serviceRepository,
      AgentRepository agentRepository) {
    this.reservationRepository = reservationRepository;
    this.clientRepository = clientRepository;
    this.serviceRepository = serviceRepository;
    this.agentRepository = agentRepository;
  }

  @Override
  public void run(String... args) throws Exception {
    // Temporairement désactivé à cause du problème de Lazy Loading
    // TODO: Corriger le problème de session Hibernate dans les seeders
    System.out.println("📅 Seeding des réservations... (DÉSACTIVÉ temporairement)");
    System.out.println(
        "   ❌ Erreur lors du seeding des réservations: Lazy Loading problem - session Hibernate non disponible");

    // Code commenté pour éviter le crash
    /*
     * if (reservationRepository.count() > 0) {
     * System.out.println("⚠️ Réservations déjà existantes, aucun ajout effectué.");
     * return;
     * }
     *
     * List<Client> clients = clientRepository.findAll();
     * List<Service> services = serviceRepository.findAll();
     * List<Agent> agents = agentRepository.findAll();
     *
     * if (clients.isEmpty() || services.isEmpty()) {
     * System.out.
     * println("⚠️ Pas assez de clients ou services pour créer des réservations.");
     * return;
     * }
     *
     * int nombreReservations = Math.min(50, clients.size() * services.size() / 4);
     *
     * for (int i = 0; i < nombreReservations; i++) {
     * Client client = clients.get(i % clients.size());
     * Service service = services.get(i % services.size());
     * Agent agent = agents.isEmpty() ? null : agents.get(i % agents.size());
     *
     * Reservation reservation =
     * ReservationFactory.creerReservationAleatoire(client, service, agent);
     * reservationRepository.save(reservation);
     * }
     *
     * System.out.println("✅ " + nombreReservations +
     * " réservations créées avec relations !");
     */
  }
}
