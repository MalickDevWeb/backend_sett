package malick.devweb.sett_back.data.factory;

import com.github.javafaker.Faker;

import malick.devweb.sett_back.entity.Agent;
import malick.devweb.sett_back.entity.Client;
import malick.devweb.sett_back.entity.Paiement;
import malick.devweb.sett_back.entity.Reservation;
import malick.devweb.sett_back.entity.enums.StatusPaiementEnum;

import java.math.BigDecimal;

public class PaiementFactory {
  private static final Faker faker = new Faker(new java.util.Locale("fr"));

  private static final String[] methodesPaiement = { "ORANGE_MONEY", "WAVE", "ESPECES" };

  public static Paiement creerPaiementAleatoire(Reservation reservation, Client client) {
    return creerPaiementAleatoire(reservation, client, null);
  }

  public static Paiement creerPaiementAleatoire(Reservation reservation, Client client, Agent agent) {
    String methodePaiement = methodesPaiement[faker.number().numberBetween(0, methodesPaiement.length)];
    BigDecimal montant = reservation.getPrixTotal() != null ? BigDecimal.valueOf(reservation.getPrixTotal())
        : BigDecimal.valueOf(faker.number().randomDouble(2, 1000, 50000));

    Paiement paiement = new Paiement(reservation, client, methodePaiement, montant);

    // Assigner agent si fourni
    if (agent != null) {
      paiement.setAgent(agent);
    }

    // Statut aléatoire basé sur la logique métier
    StatusPaiementEnum[] statuts = { StatusPaiementEnum.EN_ATTENTE, StatusPaiementEnum.REUSSI,
        StatusPaiementEnum.ECHOUE };
    StatusPaiementEnum statut = statuts[faker.number().numberBetween(0, statuts.length)];
    paiement.setStatut(statut);

    // Si paiement réussi, ajouter détails de transaction
    if (statut == StatusPaiementEnum.REUSSI) {
      paiement.setReferenceTransaction("TXN" + faker.number().digits(12));
      paiement.setDetailsTransaction("Paiement traité avec succès via " + methodePaiement);

      // Calculer commission (15% par défaut)
      BigDecimal tauxCommission = BigDecimal.valueOf(15.0);
      paiement.calculerCommission(tauxCommission);

      // Parfois payer la commission
      if (faker.bool().bool()) {
        paiement.payerCommission();
      }
    } else if (statut == StatusPaiementEnum.ECHOUE) {
      paiement.setDetailsTransaction("Échec du paiement: " + faker.lorem().sentence());
    }

    // Métadonnées JSON
    paiement.setMetadata("{\"source\":\"seeder\",\"timestamp\":\"" + java.time.LocalDateTime.now() + "\"}");

    // Frais de service aléatoires
    paiement.setFraisService(BigDecimal.valueOf(faker.number().randomDouble(2, 0, 500)));

    return paiement;
  }
}
