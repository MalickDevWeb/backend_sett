package malick.devweb.sett_back.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import malick.devweb.sett_back.dto.reponses.ReponseMethodePaiement;
import malick.devweb.sett_back.dto.reponses.ReponsePaiement;
import malick.devweb.sett_back.dto.requetes.RequetePaiement;
import malick.devweb.sett_back.entity.Paiement;
import malick.devweb.sett_back.entity.Reservation;
import malick.devweb.sett_back.entity.enums.StatusPaiementEnum;
import malick.devweb.sett_back.exception.ExceptionMetier;
import malick.devweb.sett_back.exception.ExceptionRessourceNonTrouvee;
import malick.devweb.sett_back.repository.PaiementRepository;
import malick.devweb.sett_back.repository.RepositoryReservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServicePaiement {

  private final PaiementRepository paiementRepository;
  private final RepositoryReservation reservationRepository;

  // Configuration des méthodes de paiement
  private static final BigDecimal TAUX_COMMISSION_DEFAUT = new BigDecimal("0.20"); // 20%
  private static final int TIMEOUT_PAIEMENT_MINUTES = 15;

  /**
   * Initie un paiement pour une réservation
   */
  @Transactional
  public ReponsePaiement initierPaiement(RequetePaiement requete, UUID clientId) {
    log.info("Initiation de paiement pour réservation: {}", requete.getReservationId());

    // Vérifier que la réservation existe et appartient au client
    Reservation reservation = reservationRepository.findById(requete.getReservationId())
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Réservation non trouvée"));

    if (!reservation.getClient().getId().equals(clientId)) {
      throw new ExceptionMetier("Accès non autorisé à cette réservation");
    }

    // Vérifier qu'il n'y a pas déjà un paiement réussi pour cette réservation
    Optional<Paiement> paiementExistant = paiementRepository.findAll().stream()
        .filter(p -> p.getReservation() != null && p.getReservation().getId().equals(requete.getReservationId()))
        .filter(p -> p.getStatut() == StatusPaiementEnum.REUSSI)
        .findFirst();

    if (paiementExistant.isPresent()) {
      throw new ExceptionMetier("Un paiement réussi existe déjà pour cette réservation");
    }

    // Créer le paiement
    Paiement paiement = new Paiement();
    paiement.setReservation(reservation);
    paiement.setClient(reservation.getClient());
    paiement.setAgent(reservation.getAgent());
    paiement.setMethodePaiement(requete.getMethodePaiement());
    paiement.setMontant(requete.getMontant());
    paiement.setStatut(StatusPaiementEnum.EN_ATTENTE);
    paiement.setEstRemboursable(true);

    // Calculer la commission
    paiement.calculerCommission(TAUX_COMMISSION_DEFAUT);

    Paiement paiementSauvegarde = paiementRepository.save(paiement);
    log.info("Paiement initié avec référence: {}", paiementSauvegarde.getReferencePaiement());

    return convertirEnReponse(paiementSauvegarde);
  }

  /**
   * Récupère les détails d'un paiement
   */
  public ReponsePaiement consulterPaiement(String referencePaiement, UUID clientId) {
    Paiement paiement = paiementRepository.findByReferencePaiement(referencePaiement)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Paiement non trouvé"));

    // Vérifier les droits d'accès
    if (!paiement.getClient().getId().equals(clientId)) {
      throw new ExceptionMetier("Accès non autorisé à ce paiement");
    }

    return convertirEnReponse(paiement);
  }

  /**
   * Confirme un paiement (via webhook)
   */
  @Transactional
  public void confirmerPaiement(String referenceExterne, String status, BigDecimal montantRecu) {
    log.info("Confirmation de paiement - Référence externe: {}, Status: {}", referenceExterne, status);

    Optional<Paiement> paiementOpt = paiementRepository.findByReferenceTransaction(referenceExterne);
    if (paiementOpt.isEmpty()) {
      // Essayer de trouver par référence de paiement
      paiementOpt = paiementRepository.findByReferencePaiement(referenceExterne);
    }

    if (paiementOpt.isEmpty()) {
      log.warn("Paiement non trouvé pour référence: {}", referenceExterne);
      return;
    }

    Paiement paiement = paiementOpt.get();

    if ("SUCCESS".equalsIgnoreCase(status) || "SUCCESSFUL".equalsIgnoreCase(status)) {
      paiement.traiter(referenceExterne, "Paiement confirmé via webhook");
      log.info("Paiement confirmé: {}", paiement.getReferencePaiement());
    } else {
      paiement.echouer("Échec du paiement: " + status);
      log.warn("Paiement échoué: {}", paiement.getReferencePaiement());
    }

    paiementRepository.save(paiement);
  }

  /**
   * Annule un paiement
   */
  @Transactional
  public void annulerPaiement(String referencePaiement, String raison, UUID clientId) {
    Paiement paiement = paiementRepository.findByReferencePaiement(referencePaiement)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Paiement non trouvé"));

    if (!paiement.getClient().getId().equals(clientId)) {
      throw new ExceptionMetier("Accès non autorisé à ce paiement");
    }

    if (paiement.getStatut() != StatusPaiementEnum.EN_ATTENTE) {
      throw new ExceptionMetier("Seuls les paiements en attente peuvent être annulés");
    }

    paiement.echouer("Annulé par le client: " + raison);
    paiementRepository.save(paiement);

    log.info("Paiement annulé: {}", referencePaiement);
  }

  /**
   * Traite un remboursement
   */
  @Transactional
  public void rembourserPaiement(String referencePaiement, BigDecimal montantRemboursement,
      String raison, String methodeRemboursement) {
    Paiement paiement = paiementRepository.findByReferencePaiement(referencePaiement)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Paiement non trouvé"));

    if (paiement.getStatut() != StatusPaiementEnum.REUSSI) {
      throw new ExceptionMetier("Seuls les paiements réussis peuvent être remboursés");
    }

    if (montantRemboursement == null) {
      montantRemboursement = paiement.getMontant();
    }

    String referenceRemboursement = "REFUND_" + System.currentTimeMillis();
    paiement.rembourser(referenceRemboursement);

    paiementRepository.save(paiement);
    log.info("Remboursement traité pour paiement: {}", referencePaiement);
  }

  /**
   * Récupère l'historique des paiements d'un client
   */
  public Page<ReponsePaiement> getHistoriquePaiements(UUID clientId, Pageable pageable) {
    Page<Paiement> paiements = paiementRepository.findByClientId(clientId, pageable);
    return paiements.map(this::convertirEnReponse);
  }

  /**
   * Récupère toutes les méthodes de paiement disponibles
   */
  public List<ReponseMethodePaiement> getMethodesPaiement() {
    return Arrays.asList(
        new ReponseMethodePaiement("ORANGE_MONEY", "Orange Money",
            new BigDecimal("500"), new BigDecimal("1000"), new BigDecimal("1000000"),
            "2-5 minutes", true, "Paiement mobile Orange",
            "Composez #144# et suivez les instructions"),

        new ReponseMethodePaiement("WAVE", "Wave",
            new BigDecimal("300"), new BigDecimal("500"), new BigDecimal("500000"),
            "Instantané", true, "Paiement mobile Wave",
            "Ouvrez l'app Wave et scannez le QR code"),

        new ReponseMethodePaiement("FREE_MONEY", "Free Money",
            new BigDecimal("200"), new BigDecimal("500"), new BigDecimal("200000"),
            "1-3 minutes", false, "Paiement mobile Free",
            "Service temporairement indisponible"));
  }

  /**
   * Récupère les paiements en attente
   */
  public List<ReponsePaiement> getPaiementsEnAttente() {
    List<Paiement> paiements = paiementRepository.findPendingPayments();
    return paiements.stream()
        .map(this::convertirEnReponse)
        .collect(Collectors.toList());
  }

  /**
   * Force le statut d'un paiement (admin uniquement)
   */
  @Transactional
  public void forcerStatutPaiement(String referencePaiement, StatusPaiementEnum nouveauStatut) {
    Paiement paiement = paiementRepository.findByReferencePaiement(referencePaiement)
        .orElseThrow(() -> new ExceptionRessourceNonTrouvee("Paiement non trouvé"));

    paiement.setStatut(nouveauStatut);
    if (nouveauStatut == StatusPaiementEnum.REUSSI) {
      paiement.setDateConfirmation(LocalDateTime.now());
    }

    paiementRepository.save(paiement);
    log.info("Statut forcé pour paiement {}: {}", referencePaiement, nouveauStatut);
  }

  /**
   * Nettoie les paiements expirés
   */
  @Transactional
  public void nettoyerPaiementsExpires() {
    LocalDateTime dateExpiration = LocalDateTime.now().minusMinutes(TIMEOUT_PAIEMENT_MINUTES);
    List<Paiement> paiementsExpires = paiementRepository.findExpiredPayments(
        StatusPaiementEnum.EN_ATTENTE, dateExpiration);

    for (Paiement paiement : paiementsExpires) {
      paiement.echouer("Paiement expiré (timeout)");
      paiementRepository.save(paiement);
    }

    log.info("{} paiements expirés nettoyés", paiementsExpires.size());
  }

  /**
   * Convertit une entité Paiement en DTO de réponse
   */
  private ReponsePaiement convertirEnReponse(Paiement paiement) {
    return new ReponsePaiement(
        paiement.getId(),
        paiement.getReferencePaiement(),
        paiement.getReservation() != null ? paiement.getReservation().getId() : null,
        paiement.getClient() != null ? paiement.getClient().getId() : null,
        paiement.getClient() != null ? paiement.getClient().getNomComplet() : null,
        paiement.getAgent() != null ? paiement.getAgent().getId() : null,
        paiement.getAgent() != null ? paiement.getAgent().getNomComplet() : null,
        paiement.getMontant(),
        paiement.getMethodePaiement(),
        paiement.getStatut().toString(),
        paiement.getReferenceTransaction(),
        paiement.getDetailsTransaction(),
        paiement.getDateCreation(),
        paiement.getDateTraitement(),
        paiement.getDateConfirmation(),
        paiement.getEstRemboursable(),
        paiement.getTauxCommission(),
        paiement.getMontantCommission(),
        paiement.getDateCommissionPayee(),
        paiement.getEstCommissionPayee(),
        paiement.getFraisService(),
        paiement.getMontantNet(),
        paiement.getMetadata());
  }
}
