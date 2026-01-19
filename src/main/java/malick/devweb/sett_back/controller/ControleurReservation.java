package malick.devweb.sett_back.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import malick.devweb.sett_back.dto.reponses.ReponseReservation;
import malick.devweb.sett_back.dto.requetes.RequeteCreationReservation;
import malick.devweb.sett_back.dto.requetes.RequeteModificationReservation;
import malick.devweb.sett_back.entity.Reservation;
import malick.devweb.sett_back.service.ServiceReservation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.UUID;

@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Reservation Management", description = "Gestion des réservations de service")
public class ControleurReservation {

  @Autowired
  private ServiceReservation serviceReservation;

  // ============================
  // ENDPOINTS DE LECTURE
  // ============================

  @GetMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
  @Operation(summary = "Lister toutes les réservations", description = "Récupère une liste paginée de toutes les réservations")
  public ResponseEntity<Page<Reservation>> getAllReservations(Pageable pageable) {
    Page<Reservation> reservations = serviceReservation.getAllReservations(pageable);
    return ResponseEntity.ok(reservations);
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT') or @securityService.isReservationOwner(#id)")
  @Operation(summary = "Récupérer une réservation", description = "Récupère les détails d'une réservation spécifique")
  public ResponseEntity<ReponseReservation> getReservationById(
      @Parameter(description = "ID de la réservation", required = true) @PathVariable UUID id) {
    Reservation reservation = serviceReservation.getReservationById(id);
    ReponseReservation response = serviceReservation.mapToReponseReservation(reservation);
    return ResponseEntity.ok(response);
  }

  @GetMapping("/clients/{clientId}/reservations")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT') or @securityService.isClientOwner(#clientId)")
  @Operation(summary = "Réservations d'un client", description = "Liste les réservations d'un client spécifique")
  public ResponseEntity<Page<Reservation>> getReservationsByClient(
      @Parameter(description = "ID du client", required = true) @PathVariable Long clientId,
      Pageable pageable) {
    Page<Reservation> reservations = serviceReservation.getReservationsByClient(clientId, pageable);
    return ResponseEntity.ok(reservations);
  }

  @GetMapping("/agents/{agentId}/reservations")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT') or @securityService.isAgentOwner(#agentId)")
  @Operation(summary = "Réservations d'un agent", description = "Liste les réservations assignées à un agent")
  public ResponseEntity<Page<Reservation>> getReservationsByAgent(
      @Parameter(description = "ID de l'agent", required = true) @PathVariable Long agentId,
      Pageable pageable) {
    Page<Reservation> reservations = serviceReservation.getReservationsByAgent(agentId, pageable);
    return ResponseEntity.ok(reservations);
  }

  @GetMapping("/status/{statut}")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
  @Operation(summary = "Réservations par statut", description = "Liste les réservations filtrées par statut")
  public ResponseEntity<Page<Reservation>> getReservationsByStatus(
      @Parameter(description = "Statut de la réservation", required = true) @PathVariable String statut,
      Pageable pageable) {
    Page<Reservation> reservations = serviceReservation.getReservationsByStatus(statut, pageable);
    return ResponseEntity.ok(reservations);
  }

  // ============================
  // ENDPOINTS DE CRÉATION
  // ============================

  @PostMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
  @Operation(summary = "Créer une réservation", description = "Crée une nouvelle réservation de service")
  public ResponseEntity<ReponseReservation> createReservation(
      @Valid @RequestBody RequeteCreationReservation request) {
    Reservation reservation = serviceReservation.creerReservation(request);
    ReponseReservation response = serviceReservation.mapToReponseReservation(reservation);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  // ============================
  // ENDPOINTS DE MODIFICATION
  // ============================

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN') or @securityService.isReservationOwner(#id)")
  @Operation(summary = "Modifier une réservation", description = "Modifie une réservation existante")
  public ResponseEntity<Reservation> updateReservation(
      @Parameter(description = "ID de la réservation", required = true) @PathVariable UUID id,
      @Valid @RequestBody RequeteModificationReservation request) {
    Reservation reservation = serviceReservation.modifierReservation(id, request);
    return ResponseEntity.ok(reservation);
  }

  // ============================
  // ENDPOINTS DE GESTION DU STATUT
  // ============================

  @PatchMapping("/{id}/confirm")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
  @Operation(summary = "Confirmer une réservation", description = "Confirme une réservation en attente")
  public ResponseEntity<Reservation> confirmReservation(
      @Parameter(description = "ID de la réservation", required = true) @PathVariable UUID id) {
    Reservation reservation = serviceReservation.confirmerReservation(id);
    return ResponseEntity.ok(reservation);
  }

  @PatchMapping("/{id}/cancel")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT') or @securityService.isReservationOwner(#id)")
  @Operation(summary = "Annuler une réservation", description = "Annule une réservation avec une raison")
  public ResponseEntity<Reservation> cancelReservation(
      @Parameter(description = "ID de la réservation", required = true) @PathVariable UUID id,
      @Parameter(description = "Raison de l'annulation") @RequestParam String raison) {
    Reservation reservation = serviceReservation.annulerReservation(id, raison);
    return ResponseEntity.ok(reservation);
  }

  @PatchMapping("/{id}/assign-agent")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
  @Operation(summary = "Assigner un agent", description = "Assigne un agent à une réservation")
  public ResponseEntity<Reservation> assignAgent(
      @Parameter(description = "ID de la réservation", required = true) @PathVariable UUID id,
      @Parameter(description = "ID de l'agent", required = true) @RequestParam Long agentId) {
    Reservation reservation = serviceReservation.assignerAgent(id, agentId);
    return ResponseEntity.ok(reservation);
  }

  @PatchMapping("/{id}/start")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
  @Operation(summary = "Démarrer le service", description = "Marque le début du service")
  public ResponseEntity<Reservation> startService(
      @Parameter(description = "ID de la réservation", required = true) @PathVariable UUID id) {
    Reservation reservation = serviceReservation.demarrerService(id);
    return ResponseEntity.ok(reservation);
  }

  @PatchMapping("/{id}/complete")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
  @Operation(summary = "Terminer le service", description = "Marque la fin du service")
  public ResponseEntity<Reservation> completeService(
      @Parameter(description = "ID de la réservation", required = true) @PathVariable UUID id) {
    Reservation reservation = serviceReservation.terminerService(id);
    return ResponseEntity.ok(reservation);
  }

  @PatchMapping("/{id}/payment-status")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Mettre à jour le statut de paiement", description = "Change le statut de paiement de la réservation")
  public ResponseEntity<Reservation> updatePaymentStatus(
      @Parameter(description = "ID de la réservation", required = true) @PathVariable UUID id,
      @Parameter(description = "Nouveau statut de paiement", required = true) @RequestParam String statut) {
    Reservation reservation = serviceReservation.updatePaymentStatus(id, statut);
    return ResponseEntity.ok(reservation);
  }

  @PostMapping("/{id}/notes")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
  @Operation(summary = "Ajouter des notes", description = "Ajoute des notes internes à une réservation")
  public ResponseEntity<Reservation> addNotes(
      @Parameter(description = "ID de la réservation", required = true) @PathVariable UUID id,
      @Parameter(description = "Notes à ajouter", required = true) @RequestParam String notes) {
    Reservation reservation = serviceReservation.addNotes(id, notes);
    return ResponseEntity.ok(reservation);
  }

  // ============================
  // ENDPOINTS DE SUPPRESSION
  // ============================

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN') or @securityService.isReservationOwner(#id)")
  @Operation(summary = "Supprimer une réservation", description = "Supprime définitivement une réservation (seulement si en attente)")
  public ResponseEntity<Void> deleteReservation(
      @Parameter(description = "ID de la réservation", required = true) @PathVariable UUID id) {
    serviceReservation.supprimerReservation(id);
    return ResponseEntity.noContent().build();
  }
}
