package malick.devweb.sett_back.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import malick.devweb.sett_back.core.langues.francais.HttpConstantesFrancais;
import malick.devweb.sett_back.dto.reponses.ReponseAdresse;
import malick.devweb.sett_back.dto.requetes.RequeteAjoutAdresse;
import malick.devweb.sett_back.dto.requetes.RequeteUpdateAdresse;
import malick.devweb.sett_back.entity.Adresse;
import malick.devweb.sett_back.service.ServiceAdresse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/addresses")
@Tag(name = "Address Management", description = "Gestion des adresses")
public class ControleurAdresse {

  @Autowired
  private ServiceAdresse serviceAdresse;

  /**
   * GET /api/addresses/{id} - Récupérer une adresse spécifique
   * [PRIORITY: P0 - CRITICAL]
   */
  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT') or @securityService.isAddressOwner(#id)")
  @Operation(summary = "Récupérer une adresse spécifique", description = "Récupère les détails d'une adresse spécifique par son ID")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Adresse trouvée", content = @Content(schema = @Schema(implementation = ReponseAdresse.class))),
      @ApiResponse(responseCode = "404", description = "Adresse non trouvée"),
      @ApiResponse(responseCode = "401", description = "Non authentifié")
  })
  public ResponseEntity<ReponseAdresse> getAddressById(
      @Parameter(description = "ID de l'adresse", required = true) @PathVariable Long id) {
    Adresse adresse = serviceAdresse.getById(id);
    return ResponseEntity.ok(ReponseAdresse.fromEntity(adresse));
  }

  /**
   * PUT /api/addresses/{id} - Modifier une adresse
   * [PRIORITY: P0 - CRITICAL]
   */
  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN') or @securityService.isAddressOwner(#id)")
  @Operation(summary = "Modifier une adresse", description = "Met à jour les informations d'une adresse existante")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Adresse modifiée", content = @Content(schema = @Schema(implementation = ReponseAdresse.class))),
      @ApiResponse(responseCode = "404", description = "Adresse non trouvée"),
      @ApiResponse(responseCode = "400", description = "Données invalides"),
      @ApiResponse(responseCode = "401", description = "Non authentifié")
  })
  public ResponseEntity<ReponseAdresse> updateAddress(
      @Parameter(description = "ID de l'adresse", required = true) @PathVariable Long id,
      @Valid @RequestBody RequeteUpdateAdresse request) {
    Adresse adresse = serviceAdresse.update(id, request);
    return ResponseEntity.ok(ReponseAdresse.fromEntity(adresse));
  }

  /**
   * DELETE /api/addresses/{id} - Supprimer une adresse
   * [PRIORITY: P1 - HIGH]
   */
  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN') or @securityService.isAddressOwner(#id)")
  @Operation(summary = "Supprimer une adresse", description = "Supprime définitivement une adresse")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "204", description = "Adresse supprimée"),
      @ApiResponse(responseCode = "404", description = "Adresse non trouvée"),
      @ApiResponse(responseCode = "401", description = "Non authentifié")
  })
  public ResponseEntity<Void> deleteAddress(
      @Parameter(description = "ID de l'adresse à supprimer", required = true) @PathVariable Long id) {
    serviceAdresse.delete(id);
    return ResponseEntity.noContent().build();
  }

  /**
   * PATCH /api/addresses/{id}/set-primary - Définir une adresse comme adresse
   * principale
   * [PRIORITY: P1 - HIGH]
   */
  @PatchMapping("/{id}/set-primary")
  @PreAuthorize("hasAnyRole('ADMIN') or @securityService.isAddressOwner(#id)")
  @Operation(summary = "Définir une adresse comme adresse principale", description = "Marque une adresse comme étant l'adresse principale du client")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Adresse définie comme principale", content = @Content(schema = @Schema(implementation = ReponseAdresse.class))),
      @ApiResponse(responseCode = "404", description = "Adresse non trouvée"),
      @ApiResponse(responseCode = "401", description = "Non authentifié")
  })
  public ResponseEntity<ReponseAdresse> setPrimaryAddress(
      @Parameter(description = "ID de l'adresse", required = true) @PathVariable Long id) {
    Adresse adresse = serviceAdresse.setPrimary(id);
    return ResponseEntity.ok(ReponseAdresse.fromEntity(adresse));
  }
}
