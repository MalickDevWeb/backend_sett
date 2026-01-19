package malick.devweb.sett_back.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import malick.devweb.sett_back.dto.reponses.ReponseOptionService;
import malick.devweb.sett_back.dto.requetes.RequeteCreationOptionService;
import malick.devweb.sett_back.dto.requetes.RequeteUpdateOptionService;
import malick.devweb.sett_back.service.ServiceOptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Options de Service", description = "Gestion des options disponibles pour chaque service")
public class ControleurOptionService {

  @Autowired
  private ServiceOptionService serviceOptionService;

  // ============================
  // Récupération des options
  // ============================

  @GetMapping("/services/{serviceId}/options")
  @Operation(summary = "Lister les options d'un service", description = "Récupère toutes les options actives pour un service spécifique")
  public ResponseEntity<List<ReponseOptionService>> getOptionsByService(
      @Parameter(description = "ID du service") @PathVariable Long serviceId) {
    List<ReponseOptionService> options = serviceOptionService.getOptionsByService(serviceId);
    return ResponseEntity.ok(options);
  }

  @GetMapping("/options/{id}")
  @Operation(summary = "Récupérer une option par ID", description = "Récupère les détails d'une option spécifique")
  public ResponseEntity<ReponseOptionService> getOptionById(
      @Parameter(description = "ID de l'option") @PathVariable Long id) {
    ReponseOptionService option = serviceOptionService.getOptionById(id);
    return ResponseEntity.ok(option);
  }

  // ============================
  // Gestion des options (ADMIN)
  // ============================

  @PostMapping("/services/{serviceId}/options")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Créer une option pour un service", description = "Ajoute une nouvelle option à un service existant")
  public ResponseEntity<ReponseOptionService> createOption(
      @Parameter(description = "ID du service") @PathVariable Long serviceId,
      @RequestBody RequeteCreationOptionService request) {
    ReponseOptionService option = serviceOptionService.createOption(serviceId, request);
    return ResponseEntity.status(201).body(option);
  }

  @PutMapping("/options/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Modifier une option", description = "Met à jour les informations d'une option existante")
  public ResponseEntity<ReponseOptionService> updateOption(
      @Parameter(description = "ID de l'option") @PathVariable Long id,
      @RequestBody RequeteUpdateOptionService request) {
    ReponseOptionService option = serviceOptionService.updateOption(id, request);
    return ResponseEntity.ok(option);
  }

  @DeleteMapping("/options/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Supprimer une option", description = "Supprime définitivement une option de service")
  public ResponseEntity<Void> deleteOption(
      @Parameter(description = "ID de l'option") @PathVariable Long id) {
    serviceOptionService.deleteOption(id);
    return ResponseEntity.noContent().build();
  }

  @PatchMapping("/options/{id}/activate")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Activer/désactiver une option", description = "Change le statut actif/inactif d'une option")
  public ResponseEntity<ReponseOptionService> toggleActive(
      @Parameter(description = "ID de l'option") @PathVariable Long id) {
    ReponseOptionService option = serviceOptionService.toggleActive(id);
    return ResponseEntity.ok(option);
  }
}
