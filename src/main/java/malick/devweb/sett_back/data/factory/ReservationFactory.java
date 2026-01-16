package malick.devweb.sett_back.data.factory;

import com.github.javafaker.Faker;

import malick.devweb.sett_back.entity.Agent;
import malick.devweb.sett_back.entity.Client;
import malick.devweb.sett_back.entity.Reservation;
import malick.devweb.sett_back.entity.Service;
import malick.devweb.sett_back.entity.enums.StatusPaiementEnum;
import malick.devweb.sett_back.entity.enums.StatusServiceEnum;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationFactory {
  private static final Faker faker = new Faker(new java.util.Locale("fr"));

  private static final String[] methodesPaiement = {"ORANGE_MONEY", "WAVE", "ESPECES"};

  public static Reservation creerReservationAleatoire(Client client, Service service) {
    return creerReservationAleatoire(client, service, null);
  }

  public static Reservation creerReservationAleatoire(Client client, Service service, Agent agent) {
    // Générer une date planifiée dans les prochains jours
    LocalDateTime datePlanifiee = LocalDateTime.now().plusDays(faker.number().numberBetween(1, 30))
        .plusHours(faker.number().numberBetween(8, 18)); // Entre 8h et 18h

    // Sélectionner quelques options si disponibles
    List<Long> optionsSelectionnees = new ArrayList<>();
    if (service.getOptions() != null && !service.getOptions().isEmpty()) {
      int nbOptions = faker.number().numberBetween(0, Math.min(3, service.getOptions().size()));
      for (int i = 0; i < nbOptions; i++) {
        int randomIndex = faker.number().numberBetween(0, service.getOptions().size());
        Long optionId = service.getOptions().get(randomIndex).getId();
        if (!optionsSelectionnees.contains(optionId)) {
          optionsSelectionnees.add(optionId);
        }
      }
    }

    double prixTotal = service.calculerPrixTotal(optionsSelectionnees);

    Reservation reservation = new Reservation(client, service, datePlanifiee, prixTotal);

    // Numéro de réservation unique
    reservation.setNumeroReservation("RES" + System.currentTimeMillis() + faker.number().digits(3));

    // Options sélectionnées
    reservation.setOptions(optionsSelectionnees);

    // Statut aléatoire
    StatusServiceEnum[] statuts = {StatusServiceEnum.EN_ENTENTE, StatusServiceEnum.EN_COURS, StatusServiceEnum.TERMINE, StatusServiceEnum.ANNULEE};
    reservation.setStatut(statuts[faker.number().numberBetween(0, statuts.length)]);

    // Statut paiement
    StatusPaiementEnum[] statutsPaiement = {StatusPaiementEnum.EN_ATTENTE, StatusPaiementEnum.REUSSI, StatusPaiementEnum.ECHOUE};
    reservation.setStatutPaiement(statutsPaiement[faker.number().numberBetween(0, statutsPaiement.length)]);

    // Méthode de paiement
    reservation.setMethodePaiement(methodesPaiement[faker.number().numberBetween(0, methodesPaiement.length)]);

    // Assigner agent si fourni
    if (agent != null) {
      reservation.setAgent(agent);
    }

    // Notes et commentaires
    reservation.setNotesClient(faker.lorem().sentence());
    reservation.setNotesInternes(faker.lorem().sentence());

    // Note et commentaire si terminée
    if (reservation.getStatut() == StatusServiceEnum.TERMINE) {
      reservation.setNoteService(faker.number().numberBetween(1, 6)); // 1-5
      reservation.setCommentaireService(faker.lorem().sentence());
    }

    // Raison d'annulation si annulée
    if (reservation.getStatut() == StatusServiceEnum.ANNULEE) {
      reservation.setRaisonAnnulation(faker.lorem().sentence());
    }

    return reservation;
  }
}
