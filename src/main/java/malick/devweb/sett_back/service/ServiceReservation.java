package malick.devweb.sett_back.service;

import malick.devweb.sett_back.dto.reponses.ReponseReservation;
import malick.devweb.sett_back.dto.requetes.RequeteCreationReservation;
import malick.devweb.sett_back.dto.requetes.RequeteModificationReservation;
import malick.devweb.sett_back.entity.*;
import malick.devweb.sett_back.entity.enums.StatusPaiementEnum;
import malick.devweb.sett_back.entity.enums.StatusServiceEnum;
import malick.devweb.sett_back.exception.ExceptionRessourceNonTrouvee;
import malick.devweb.sett_back.repository.RepositoryReservation;
import malick.devweb.sett_back.repository.ServiceRepository;
import malick.devweb.sett_back.repository.UtilisateurRepository;
import malick.devweb.sett_back.repository.AgentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ServiceReservation {

  @Autowired
  private RepositoryReservation repositoryReservation;

  @Autowired
  private UtilisateurRepository utilisateurRepository;

  @Autowired
  private malick.devweb.sett_back.repository.ServiceRepository serviceRepository;

  @Autowired
  private AgentRepository agentRepository;

  // ============================
  // MÉTHODES DE BASE (VERSION SIMPLIFIÉE)
  // ============================

  public Page<Reservation> getAllReservations(Pageable pageable) {
    return repositoryReservation.findAll(pageable);
  }

  public Page<Reservation> getReservationsByClient(Long clientId, Pageable pageable) {
    return repositoryReservation.findByClientId(clientId, pageable);
  }

  public Page<Reservation> getReservationsByAgent(Long agentId, Pageable pageable) {
    return repositoryReservation.findByAgentId(agentId, pageable);
  }

  public Page<Reservation> getReservationsByStatus(String statut, Pageable pageable) {
    try {
      malick.devweb.sett_back.entity.enums.StatusServiceEnum statusEnum = malick.devweb.sett_back.entity.enums.StatusServiceEnum
          .valueOf(statut.toUpperCase());
      return repositoryReservation.findByStatut(statusEnum, pageable);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Statut invalide: " + statut);
    }
  }

  public Reservation getReservationById(UUID id) {
    return repositoryReservation.findById(id)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Réservation non trouvée avec l'ID: " + id));
  }

  public Reservation creerReservation(RequeteCreationReservation request) {
    // Vérifier que le client existe
    Client client = (Client) utilisateurRepository.findById(UUID.fromString(request.getClientId()))
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Client non trouvé"));

    // Vérifier que le service existe
    malick.devweb.sett_back.entity.Service service = serviceRepository.findById(request.getServiceId())
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Service non trouvé"));

    // Prix de base pour l'instant
    Double prixTotal = 0.0;

    // Créer la réservation
    Reservation reservation = new Reservation();
    reservation.setClient(client);
    reservation.setService(service);
    reservation.setDatePlanifiee(request.getDatePlanifiee());
    reservation.setPrixTotal(prixTotal);
    reservation.setMethodePaiement(request.getMethodePaiement());
    reservation.setNotesClient(request.getNotesClient());

    // Implémenter l'adresse
    if (request.getAdresse() != null) {
        AdresseReservation adresse = new AdresseReservation();
        adresse.setLatitude(request.getAdresse().getLatitude());
        adresse.setLongitude(request.getAdresse().getLongitude());
        adresse.setDetails(request.getAdresse().getDetails());
        adresse.setVille(request.getAdresse().getVille());
        adresse.setQuartier(request.getAdresse().getQuartier());
        adresse.setRue(request.getAdresse().getRue());
        adresse.setInstructions(request.getAdresse().getInstructions());
        reservation.setAdresse(adresse);
    }

    // Implémenter les options
    if (request.getOptionsIds() != null && !request.getOptionsIds().isEmpty()) {
        reservation.setOptions(request.getOptionsIds());
    }

    return repositoryReservation.save(reservation);
  }

  public Reservation modifierReservation(UUID id, RequeteModificationReservation request) {
    Reservation reservation = getReservationById(id);

    if (reservation.getStatut() != StatusServiceEnum.EN_ENTENTE) {
      throw new IllegalStateException("Impossible de modifier une réservation qui n'est pas en attente");
    }

    if (request.getDatePlanifiee() != null) {
      reservation.setDatePlanifiee(request.getDatePlanifiee());
    }

    if (request.getMethodePaiement() != null) {
      reservation.setMethodePaiement(request.getMethodePaiement());
    }

    // TODO: Implémenter modification adresse et options

    return repositoryReservation.save(reservation);
  }

  public Reservation confirmerReservation(UUID id) {
    Reservation reservation = getReservationById(id);

    if (reservation.getStatut() != StatusServiceEnum.EN_ENTENTE) {
      throw new IllegalStateException("Seules les réservations en attente peuvent être confirmées");
    }

    reservation.confirmer();
    return repositoryReservation.save(reservation);
  }

  public Reservation annulerReservation(UUID id, String raison) {
    Reservation reservation = getReservationById(id);

    if (!reservation.peutEtreAnnulee()) {
      throw new IllegalStateException("Cette réservation ne peut pas être annulée");
    }

    reservation.annuler(raison);
    return repositoryReservation.save(reservation);
  }

  public void supprimerReservation(UUID id) {
    Reservation reservation = getReservationById(id);

    if (reservation.getStatut() != StatusServiceEnum.EN_ENTENTE) {
      throw new IllegalStateException("Seules les réservations en attente peuvent être supprimées");
    }

    repositoryReservation.delete(reservation);
  }

  public Reservation assignerAgent(UUID id, Long agentId) {
    Reservation reservation = getReservationById(id);
    Agent agent = agentRepository.findById(java.util.UUID.fromString(agentId.toString()))
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Agent non trouvé"));

    reservation.assignerAgent(agent);
    return repositoryReservation.save(reservation);
  }

  public Reservation demarrerService(UUID id) {
    Reservation reservation = getReservationById(id);

    if (reservation.getStatut() != StatusServiceEnum.ASSIGNEE
        && reservation.getStatut() != StatusServiceEnum.EN_COURS) {
      throw new IllegalStateException("La réservation doit être assignée avant de pouvoir démarrer");
    }

    reservation.demarrerService();
    return repositoryReservation.save(reservation);
  }

  public Reservation terminerService(UUID id) {
    Reservation reservation = getReservationById(id);

    if (reservation.getStatut() != StatusServiceEnum.EN_COURS) {
      throw new IllegalStateException("Seules les réservations en cours peuvent être terminées");
    }

    reservation.terminer();
    return repositoryReservation.save(reservation);
  }

  public Reservation updatePaymentStatus(UUID id, String statut) {
    Reservation reservation = getReservationById(id);

    try {
      malick.devweb.sett_back.entity.enums.StatusPaiementEnum statusEnum = malick.devweb.sett_back.entity.enums.StatusPaiementEnum
          .valueOf(statut.toUpperCase());
      reservation.setStatutPaiement(statusEnum);
      reservation.setDateModification(LocalDateTime.now());
      return repositoryReservation.save(reservation);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Statut de paiement invalide: " + statut);
    }
  }

  public Reservation addNotes(UUID id, String notes) {
    Reservation reservation = getReservationById(id);

    String existingNotes = reservation.getNotesInternes();
    if (existingNotes == null) {
      reservation.setNotesInternes(notes);
    } else {
      reservation.setNotesInternes(existingNotes + "\n" + LocalDateTime.now() + ": " + notes);
    }

    return repositoryReservation.save(reservation);
  }

  // ============================
  // MÉTHODES DE MAPPING
  // ============================

  public ReponseReservation mapToReponseReservation(Reservation reservation) {
    ReponseReservation response = new ReponseReservation();

    response.setId(reservation.getId());
    response.setNumeroReservation(reservation.getNumeroReservation());

    // Client simplifié
    if (reservation.getClient() != null) {
      response.setClient(new ReponseReservation.ReponseClientSimple(
          reservation.getClient().getId().toString(),
          reservation.getClient().getNomComplet(),
          reservation.getClient().getEmail(),
          reservation.getClient().getNumeroTelephone()
      ));
    }

    // Service simplifié
    if (reservation.getService() != null) {
      response.setService(new ReponseReservation.ReponseServiceSimple(
          reservation.getService().getId(),
          reservation.getService().getTitre(),
          reservation.getService().getDescription(),
          reservation.getService().getPrixBase()
      ));
    }

    // Options simplifiées (TODO: implémenter récupération des options)
    response.setOptions(List.of());

    // Adresse
    if (reservation.getAdresse() != null) {
      response.setAdresse(new ReponseReservation.ReponseAdresseReservation(
          reservation.getAdresse().getLatitude(),
          reservation.getAdresse().getLongitude(),
          reservation.getAdresse().getDetails(),
          reservation.getAdresse().getVille(),
          reservation.getAdresse().getQuartier(),
          reservation.getAdresse().getRue(),
          reservation.getAdresse().getInstructions()
      ));
    }

    response.setDatePlanifiee(reservation.getDatePlanifiee());
    response.setDateDebutReelle(reservation.getDateDebutReelle());
    response.setDateFinReelle(reservation.getDateFinReelle());
    response.setStatut(reservation.getStatut());
    response.setPrixTotal(reservation.getPrixTotal());
    response.setStatutPaiement(reservation.getStatutPaiement());
    response.setMethodePaiement(reservation.getMethodePaiement());

    // Agent simplifié
    if (reservation.getAgent() != null) {
      response.setAgent(new ReponseReservation.ReponseAgentSimple(
          reservation.getAgent().getId().toString(),
          reservation.getAgent().getNomComplet(),
          reservation.getAgent().getNumeroTelephone(),
          reservation.getAgent().getEmail()
      ));
    }

    response.setNotesClient(reservation.getNotesClient());
    response.setNotesInternes(reservation.getNotesInternes());
    response.setNoteService(reservation.getNoteService());
    response.setCommentaireService(reservation.getCommentaireService());
    response.setRaisonAnnulation(reservation.getRaisonAnnulation());
    response.setDateCreation(reservation.getDateCreation());
    response.setDateModification(reservation.getDateModification());
    response.setDateModificationStatut(reservation.getDateModificationStatut());

    return response;
  }
}
