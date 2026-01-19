package malick.devweb.sett_back.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import malick.devweb.sett_back.dto.reponses.ReponseStatistiques;
import malick.devweb.sett_back.dto.reponses.ReponseStatistiques.*;
import malick.devweb.sett_back.entity.Paiement;
import malick.devweb.sett_back.entity.Reservation;
import malick.devweb.sett_back.entity.enums.StatusServiceEnum;
import malick.devweb.sett_back.entity.enums.StatusPaiementEnum;
import malick.devweb.sett_back.core.enums.StatutAgent;
import malick.devweb.sett_back.repository.PaiementRepository;
import malick.devweb.sett_back.repository.RepositoryReservation;
import malick.devweb.sett_back.repository.ClientRepository;
import malick.devweb.sett_back.repository.AgentRepository;
import malick.devweb.sett_back.repository.ServiceRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServiceStatistiques {

  private final PaiementRepository paiementRepository;
  private final RepositoryReservation reservationRepository;
  private final ClientRepository clientRepository;
  private final AgentRepository agentRepository;
  private final ServiceRepository serviceRepository;

  /**
   * Génère le tableau de bord principal
   */
  public ReponseStatistiques getDashboard() {
    LocalDateTime debutJour = LocalDate.now().atStartOfDay();
    LocalDateTime finJour = LocalDate.now().atTime(LocalTime.MAX);

    LocalDateTime debutMois = LocalDate.now().withDayOfMonth(1).atStartOfDay();
    LocalDateTime finMois = LocalDate.now().atTime(LocalTime.MAX);

    // Calculs des revenus
    BigDecimal revenuJour = paiementRepository.calculateTotalRevenue(debutJour, finJour);
    BigDecimal revenuMois = paiementRepository.calculateTotalRevenue(debutMois, finMois);

    RevenueStats revenueStats = new RevenueStats(
        revenuJour != null ? revenuJour : BigDecimal.ZERO,
        revenuMois != null ? revenuMois : BigDecimal.ZERO,
        BigDecimal.ZERO, // TODO: calculer année
        "+15.2%" // TODO: calculer évolution
    );

    // Statistiques des réservations
    List<Reservation> reservations = reservationRepository.findAll();
    long totalReservations = reservations.size();
    long reservationsConfirmees = reservations.stream()
        .filter(r -> r.getStatut() == StatusServiceEnum.ASSIGNEE || r.getStatut() == StatusServiceEnum.EN_COURS)
        .count();
    long reservationsEnCours = reservations.stream()
        .filter(r -> r.getStatut() == StatusServiceEnum.EN_COURS)
        .count();
    long reservationsTerminees = reservations.stream()
        .filter(r -> r.getStatut() == StatusServiceEnum.TERMINE)
        .count();

    ReservationStats reservationStats = new ReservationStats(
        (int) totalReservations,
        (int) reservationsConfirmees,
        (int) reservationsEnCours,
        (int) reservationsTerminees,
        (int) reservations.stream().filter(r -> r.getStatut() == StatusServiceEnum.ANNULEE).count());

    // Statistiques des paiements
    Long paiementsReussis = paiementRepository.countSuccessfulPayments(debutJour, finJour);
    List<Object[]> paiementMethods = paiementRepository.countPaymentsByMethod(debutJour, finJour);

    String methodePlusUtilisee = "ORANGE_MONEY"; // Default
    if (!paiementMethods.isEmpty()) {
      methodePlusUtilisee = (String) paiementMethods.get(0)[0];
    }

    BigDecimal tauxReussite = BigDecimal.ZERO;
    if (totalReservations > 0) {
      tauxReussite = BigDecimal.valueOf(paiementsReussis * 100.0 / totalReservations)
          .setScale(1, RoundingMode.HALF_UP);
    }

    PaymentStats paymentStats = new PaymentStats(
        tauxReussite,
        methodePlusUtilisee,
        "3.2 min", // TODO: calculer délai moyen
        revenueStats.getJour());

    // Statistiques clients
    long totalClients = clientRepository.count();
    long nouveauxClients = 0; // TODO: calculer nouveaux clients du jour

    ClientStats clientStats = new ClientStats(
        (int) nouveauxClients,
        (int) totalClients,
        BigDecimal.valueOf(4.6), // TODO: calculer satisfaction moyenne
        BigDecimal.ZERO, // TODO: calculer dépense moyenne
        BigDecimal.valueOf(85.0) // TODO: calculer taux rétention
    );

    // Statistiques agents
    long agentsActifs = agentRepository.findAll().stream()
        .filter(a -> a.getStatut() == StatutAgent.ACTIF)
        .count();

    AgentStats agentStats = new AgentStats(
        (int) agentsActifs,
        BigDecimal.valueOf(4.8), // TODO: calculer performance moyenne
        "75%", // TODO: calculer charge travail
        (int) reservationsTerminees);

    DashboardData dashboardData = new DashboardData(
        revenueStats, reservationStats, paymentStats, clientStats, agentStats);

    return new ReponseStatistiques(
        LocalDate.now().toString(),
        dashboardData,
        null, null, null, null // Données détaillées vides pour dashboard
    );
  }

  /**
   * Génère les statistiques de revenus
   */
  public List<RevenueData> getRevenueStats(LocalDateTime debut, LocalDateTime fin, String groupBy) {
    List<Paiement> paiements = paiementRepository.findAll().stream()
        .filter(p -> p.getStatut() == StatusPaiementEnum.REUSSI)
        .filter(p -> p.getDateConfirmation() != null &&
            p.getDateConfirmation().isAfter(debut) &&
            p.getDateConfirmation().isBefore(fin))
        .collect(Collectors.toList());

    if ("service".equals(groupBy)) {
      return paiements.stream()
          .collect(Collectors.groupingBy(
              p -> p.getReservation() != null && p.getReservation().getService() != null
                  ? p.getReservation().getService().getTitre()
                  : "Service inconnu",
              Collectors.reducing(BigDecimal.ZERO, Paiement::getMontant, BigDecimal::add)))
          .entrySet().stream()
          .map(entry -> new RevenueData(
              null, null, entry.getValue(), null, entry.getKey()))
          .collect(Collectors.toList());
    }

    // Groupement par jour par défaut
    return paiements.stream()
        .collect(Collectors.groupingBy(
            p -> p.getDateConfirmation().toLocalDate(),
            Collectors.reducing(BigDecimal.ZERO, Paiement::getMontant, BigDecimal::add)))
        .entrySet().stream()
        .map(entry -> new RevenueData(
            entry.getKey(), entry.getKey().toString(), entry.getValue(), "jour", null))
        .collect(Collectors.toList());
  }

  /**
   * Génère les statistiques clients
   */
  public List<ClientData> getClientStats() {
    return clientRepository.findAll().stream()
        .map(client -> {
          List<Reservation> reservationsClient = reservationRepository.findAll().stream()
              .filter(r -> r.getClient() != null && r.getClient().getId().equals(client.getId()))
              .collect(Collectors.toList());

          BigDecimal montantTotal = reservationsClient.stream()
              .filter(r -> r.getPaiement() != null && r.getPaiement().getStatut() == StatusPaiementEnum.REUSSI)
              .map(r -> r.getPaiement().getMontant())
              .reduce(BigDecimal.ZERO, BigDecimal::add);

          LocalDate derniereReservation = reservationsClient.stream()
              .filter(r -> r.getDateCreation() != null)
              .map(r -> r.getDateCreation().toLocalDate())
              .max(LocalDate::compareTo)
              .orElse(null);

          return new ClientData(
              client.getId().toString(),
              client.getNomComplet(),
              reservationsClient.size(),
              montantTotal,
              BigDecimal.valueOf(4.5), // TODO: calculer vraie satisfaction
              derniereReservation,
              "ACTIF" // TODO: déterminer statut réel
          );
        })
        .collect(Collectors.toList());
  }

  /**
   * Génère les statistiques agents
   */
  public List<AgentData> getAgentStats() {
    return agentRepository.findAll().stream()
        .map(agent -> {
          List<Reservation> reservationsAgent = reservationRepository.findAll().stream()
              .filter(r -> r.getAgent() != null && r.getAgent().getId().equals(agent.getId()))
              .collect(Collectors.toList());

          BigDecimal chiffreAffaires = reservationsAgent.stream()
              .filter(r -> r.getPaiement() != null && r.getPaiement().getStatut() == StatusPaiementEnum.REUSSI)
              .map(r -> r.getPaiement().getMontant())
              .reduce(BigDecimal.ZERO, BigDecimal::add);

          long servicesRealises = reservationsAgent.stream()
              .filter(r -> r.getStatut() == StatusServiceEnum.TERMINE)
              .count();

          return new AgentData(
              agent.getId().toString(),
              agent.getNomComplet(),
              (int) servicesRealises,
              chiffreAffaires,
              BigDecimal.valueOf(4.7), // TODO: calculer vraie note
              BigDecimal.valueOf(78.5), // TODO: calculer taux occupation
              agent.getStatut().toString());
        })
        .collect(Collectors.toList());
  }

  /**
   * Génère les statistiques services
   */
  public List<ServiceData> getServiceStats() {
    return serviceRepository.findAll().stream()
        .map(service -> {
          List<Reservation> reservationsService = reservationRepository.findAll().stream()
              .filter(r -> r.getService() != null && r.getService().getId().equals(service.getId()))
              .collect(Collectors.toList());

          BigDecimal revenusGeneres = reservationsService.stream()
              .filter(r -> r.getPaiement() != null && r.getPaiement().getStatut() == StatusPaiementEnum.REUSSI)
              .map(r -> r.getPaiement().getMontant())
              .reduce(BigDecimal.ZERO, BigDecimal::add);

          BigDecimal prixMoyen = BigDecimal.ZERO;
          if (!reservationsService.isEmpty()) {
            prixMoyen = revenusGeneres.divide(BigDecimal.valueOf(reservationsService.size()),
                2, RoundingMode.HALF_UP);
          }

          return new ServiceData(
              service.getId().toString(),
              service.getTitre(),
              service.getCategorie(),
              reservationsService.size(),
              revenusGeneres,
              BigDecimal.valueOf(4.6), // TODO: calculer vraie satisfaction
              prixMoyen);
        })
        .collect(Collectors.toList());
  }
}
