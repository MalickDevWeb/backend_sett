package malick.devweb.sett_back.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import malick.devweb.sett_back.dto.reponses.ReponseAgent;
import malick.devweb.sett_back.dto.requetes.RequeteCreationAgent;
import malick.devweb.sett_back.dto.requetes.RequeteModificationAgent;
import malick.devweb.sett_back.service.ServiceAgent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/agents")
@Tag(name = "Gestion des Agents", description = "API pour la gestion des agents du système")
public class ControleurAgent {

  @Autowired
  private ServiceAgent serviceAgent;

  // ============================
  // Récupération des agents
  // ============================

  @GetMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
  @Operation(summary = "Lister tous les agents", description = "Récupère une liste paginée de tous les agents")
  public ResponseEntity<Page<ReponseAgent>> getAllAgents(
      @Parameter(description = "Filtrer par statut") @RequestParam(required = false) String statut,
      Pageable pageable) {
    Page<ReponseAgent> agents = serviceAgent.getAllAgents(pageable, statut);
    return ResponseEntity.ok(agents);
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT') or @securityService.isAgentOwner(#id)")
  @Operation(summary = "Récupérer un agent", description = "Récupère les détails d'un agent spécifique")
  public ResponseEntity<ReponseAgent> getAgentById(
      @Parameter(description = "ID de l'agent", required = true) @PathVariable UUID id) {
    ReponseAgent agent = serviceAgent.getAgentById(id);
    return ResponseEntity.ok(agent);
  }

  // ============================
  // Gestion des agents (ADMIN)
  // ============================

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Créer un agent", description = "Crée un nouvel agent dans le système")
  public ResponseEntity<ReponseAgent> createAgent(@RequestBody RequeteCreationAgent request) {
    ReponseAgent agent = serviceAgent.createAgent(request);
    return ResponseEntity.status(201).body(agent);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or @securityService.isAgentOwner(#id)")
  @Operation(summary = "Modifier un agent", description = "Met à jour les informations d'un agent")
  public ResponseEntity<ReponseAgent> updateAgent(
      @Parameter(description = "ID de l'agent", required = true) @PathVariable UUID id,
      @RequestBody RequeteModificationAgent request) {
    ReponseAgent agent = serviceAgent.updateAgent(id, request);
    return ResponseEntity.ok(agent);
  }

  @PatchMapping("/{id}/status")
  @PreAuthorize("hasRole('ADMIN') or @securityService.isAgentOwner(#id)")
  @Operation(summary = "Changer le statut", description = "Met à jour le statut de disponibilité d'un agent")
  public ResponseEntity<ReponseAgent> updateStatus(
      @Parameter(description = "ID de l'agent", required = true) @PathVariable UUID id,
      @Parameter(description = "Nouveau statut", required = true) @RequestParam String statut) {
    ReponseAgent agent = serviceAgent.updateStatus(id, statut);
    return ResponseEntity.ok(agent);
  }

  @PatchMapping("/{id}/location")
  @PreAuthorize("hasRole('ADMIN') or @securityService.isAgentOwner(#id)")
  @Operation(summary = "Mettre à jour la localisation", description = "Met à jour les coordonnées GPS de l'agent")
  public ResponseEntity<ReponseAgent> updateLocation(
      @Parameter(description = "ID de l'agent", required = true) @PathVariable UUID id,
      @Parameter(description = "Latitude", required = true) @RequestParam Double latitude,
      @Parameter(description = "Longitude", required = true) @RequestParam Double longitude) {
    ReponseAgent agent = serviceAgent.updateLocation(id, latitude, longitude);
    return ResponseEntity.ok(agent);
  }
}
