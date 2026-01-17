package malick.devweb.sett_back.data.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import malick.devweb.sett_back.data.factory.PaiementFactory;
import malick.devweb.sett_back.entity.Paiement;
import malick.devweb.sett_back.entity.Reservation;
import malick.devweb.sett_back.repository.PaiementRepository;
import malick.devweb.sett_back.repository.ReservationRepository;

import java.util.List;

@Component
@ConditionalOnProperty(value = "app.seeding.enabled", havingValue = "true", matchIfMissing = true)
public class PaiementSeeder implements CommandLineRunner {

  private final PaiementRepository paiementRepository;
  private final ReservationRepository reservationRepository;

  public PaiementSeeder(PaiementRepository paiementRepository, ReservationRepository reservationRepository) {
    this.paiementRepository = paiementRepository;
    this.reservationRepository = reservationRepository;
  }

  @Override
  public void run(String... args) throws Exception {
    if (paiementRepository.count() > 0) {
      System.out.println("⚠️ Paiements déjà existants, aucun ajout effectué.");
      return;
    }

    List<Reservation> reservations = reservationRepository.findAll();

    if (reservations.isEmpty()) {
      System.out.println("⚠️ Pas de réservations pour créer des paiements.");
      return;
    }

    int nombrePaiements = 0;
    for (Reservation reservation : reservations) {
      // Créer un paiement pour certaines réservations seulement
      if (Math.random() > 0.3) { // 70% des réservations ont un paiement
        Paiement paiement = PaiementFactory.creerPaiementAleatoire(reservation, reservation.getClient());
        paiementRepository.save(paiement);
        nombrePaiements++;
      }
    }

    System.out.println("✅ " + nombrePaiements + " paiements créés pour les réservations !");
  }
}
