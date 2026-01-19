package malick.devweb.sett_back.data.factory;

import java.math.BigDecimal;
import java.time.LocalDate;
import com.github.javafaker.Faker;
import malick.devweb.sett_back.entity.Agent;
import malick.devweb.sett_back.core.enums.StatutAgent;

public class AgentFactory {

  private static final Faker faker = new Faker(new java.util.Locale("fr")); // français
  private static final String[] villesSenegal = { "Dakar", "Thiès", "Saint-Louis", "Kaolack", "Ziguinchor", "Mbour",
      "Touba", "Diourbel" };
  private static final String[] vehiculesSenegal = { "Toyota Hilux", "Peugeot 504", "Mercedes Sprinter",
      "Renault Kangoo", "Nissan Patrol" };

  private static final String[] prenoms = { "Bara", "Cheikh", "Fatou", "Sira", "Moussa", "Coumba", "Ousmane", "Adama",
      "Bebe", "Diarra" };
  private static final String[] noms = { "Diop", "Sarr", "Ndoye", "Fall", "Gueye", "Thiam", "Ba", "Cissé" };

  public static Agent creerAgentAleatoire() {

    String matricule = "AGT" + faker.number().digits(6);

    // Nom complet sénégalais
    String nomComplet = prenoms[faker.number().numberBetween(0, prenoms.length)] + " "
        + noms[faker.number().numberBetween(0, noms.length)];

    // Email sénégalais unique pour agents
    String email = nomComplet.replace(" ", ".").toLowerCase() + "@agent.sett.sn";

    // Téléphone sénégalais
    String telephone = "+22177" + faker.number().digits(7);

    Agent agent = new Agent(matricule, nomComplet, telephone);
    agent.setEmail(email);
    agent.setSpecialites(faker.job().field() + ", " + faker.job().field());

    // Zone d’intervention
    String ville1 = villesSenegal[faker.number().numberBetween(0, villesSenegal.length)];
    String ville2 = villesSenegal[faker.number().numberBetween(0, villesSenegal.length)];
    agent.setZoneIntervention(ville1 + ", " + ville2);

    // Localisation approximative Sénégal
    agent.mettreAJourLocalisation(
        BigDecimal.valueOf(faker.number().randomDouble(6, 14, 16)), // latitude
        BigDecimal.valueOf(faker.number().randomDouble(6, -17, -12)) // longitude
    );

    // Statut
    agent.setStatut(faker.options().option(StatutAgent.ACTIF, StatutAgent.SUSPENDU, StatutAgent.EN_CONGE));

    // Véhicule sénégalais
    String vehicule = vehiculesSenegal[faker.number().numberBetween(0, vehiculesSenegal.length)];
    agent.setVehicule(vehicule);
    agent.setModeleVehicule(faker.lorem().word());
    agent.setImmatriculationVehicule("SN" + faker.number().digits(6));

    // Stats et rémunération
    agent.setNoteMoyenne(BigDecimal.valueOf(faker.number().randomDouble(1, 1, 5)));
    agent.setNombreAvis(faker.number().numberBetween(0, 100));
    agent.setNombreMissionsTerminees(faker.number().numberBetween(0, 200));
    agent.setTauxSuccess(BigDecimal.valueOf(faker.number().randomDouble(2, 0, 100)));
    agent.setCommissionPourcentage(BigDecimal.valueOf(faker.number().randomDouble(2, 5, 25)));
    agent.setSalaireBase(BigDecimal.valueOf(faker.number().randomDouble(2, 50000, 200000)));
    agent.setTotalCommission(BigDecimal.valueOf(faker.number().randomDouble(2, 0, 50000)));
    agent.setDateEmbauche(LocalDate.now().minusDays(faker.number().numberBetween(0, 365 * 3)));
    agent.setDisponibilites(faker.lorem().sentence());

    // Formation
    agent.setEstForme(faker.bool().bool());
    if (agent.getEstForme()) {
      agent.setDateDerniereFormation(LocalDate.now().minusDays(faker.number().numberBetween(0, 365)));
    }

    agent.setDocumentsVerifies(faker.lorem().sentence());

    return agent;
  }
}
