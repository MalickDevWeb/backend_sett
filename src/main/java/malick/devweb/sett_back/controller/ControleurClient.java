package malick.devweb.sett_back.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import malick.devweb.sett_back.core.abstractClasse.UtilisateurAbstrait;
import malick.devweb.sett_back.dto.reponses.ReponseAdresse;
import malick.devweb.sett_back.dto.reponses.ReponseClient;
import malick.devweb.sett_back.dto.requetes.RequeteAjoutAdresse;
import malick.devweb.sett_back.dto.requetes.RequeteCreationClient;
import malick.devweb.sett_back.dto.requetes.RequeteModificationClient;
import malick.devweb.sett_back.dto.requetes.RequeteModificationProfilClient;
import malick.devweb.sett_back.dto.requetes.RequeteUpdateAdresse;
import malick.devweb.sett_back.entity.Adresse;
import malick.devweb.sett_back.entity.Client;
import malick.devweb.sett_back.core.langues.francais.HttpConstantesFrancais;
import malick.devweb.sett_back.exception.ExceptionRessourceNonTrouvee;
import malick.devweb.sett_back.service.ServiceAdresse;
import malick.devweb.sett_back.service.ServiceAuthentification;
import malick.devweb.sett_back.service.ServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/clients")
@Tag(name = "Client Management", description = "Gestion des clients - Opérations CRUD et profil\n\n" +
    "**Endpoints pour les CLIENTS :**\n" +
    "- `GET /api/clients/profile` - Mon profil\n" +
    "- `PUT /api/clients/profile` - Modifier mon profil\n" +
    "- `POST /api/clients/adresses` - Ajouter une adresse\n" +
    "- `GET /api/clients/adresses` - Mes adresses\n" +
    "- `PUT /api/clients/adresses/{id}` - Modifier une adresse\n" +
    "- `DELETE /api/clients/adresses/{id}` - Supprimer une adresse\n" +
    "- `POST /api/clients` - Créer un compte\n\n" +
    "**Rôles requis :**\n" +
    "- `CLIENT` : Accès à son propre profil et adresses\n" +
    "- `ADMIN` : Toutes les opérations CRUD\n" +
    "- `AGENT` : Lecture et gestion limitée")
public class ControleurClient {

  @Autowired
  private ServiceAuthentification serviceAuthentification;

  @Autowired
  private ServiceClient serviceClient;

  @Autowired
  private ServiceAdresse serviceAdresse;

  // ====================================================================
  // PHASE 1.1 - CLIENT MANAGEMENT (8 ENDPOINTS)
  // ====================================================================

  /**
   * GET /api/clients - Récupérer tous les clients avec pagination
   * [PRIORITY: P0 - CRITICAL]
   */
  @GetMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
  @Operation(summary = "Récupérer tous les clients", description = "Récupère une liste paginée de tous les clients avec possibilité de recherche par nom")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Liste des clients récupérée avec succès", content = @Content(schema = @Schema(type = "object"))),
      @ApiResponse(responseCode = "400", description = "Paramètres de pagination invalides"),
      @ApiResponse(responseCode = "401", description = "Non authentifié")
  })
  public ResponseEntity<Page<ReponseClient>> getAllClients(
      @Parameter(description = "Numéro de page (0-indexed)") @RequestParam(defaultValue = "0") int page,
      @Parameter(description = "Nombre d'éléments par page") @RequestParam(defaultValue = "20") int size,
      @Parameter(description = "Critère de recherche (nom du client)") @RequestParam(required = false) String searchTerm) {
    Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);
    Page<Client> clientsPage = serviceClient.getTousLesClients(pageable, searchTerm);
    Page<ReponseClient> responsePage = clientsPage.map(this::mapToReponseClient);
    return ResponseEntity.ok(responsePage);
  }

  /**
   * GET /api/clients/{id} - Récupérer un client spécifique
   * [PRIORITY: P0 - CRITICAL]
   */
  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT') or @securityService.isClientSelf(#id)")
  @Operation(summary = "Récupérer un client par ID", description = "Récupère les détails complets d'un client spécifique avec ses adresses et réservations")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Client trouvé", content = @Content(schema = @Schema(implementation = ReponseClient.class))),
      @ApiResponse(responseCode = "404", description = "Client non trouvé"),
      @ApiResponse(responseCode = "401", description = "Non authentifié")
  })
  public ResponseEntity<ReponseClient> getClientById(
      @Parameter(description = "ID du client", required = true) @PathVariable Long id) {
    Client client = serviceClient.getClientById(id);
    ReponseClient reponse = mapToReponseClient(client);
    return ResponseEntity.ok(reponse);
  }

  /**
   * GET /api/clients/phone/{numeroTelephone} - Chercher par téléphone
   * [PRIORITY: P0 - CRITICAL]
   */
  @GetMapping("/phone/{numeroTelephone}")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
  @Operation(summary = "Chercher un client par numéro de téléphone", description = "Récupère un client en utilisant son numéro de téléphone comme clé de recherche")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Client trouvé", content = @Content(schema = @Schema(implementation = ReponseClient.class))),
      @ApiResponse(responseCode = "404", description = "Aucun client trouvé avec ce numéro")
  })
  public ResponseEntity<ReponseClient> findByPhone(
      @Parameter(description = "Numéro de téléphone sénégalais avec indicatif (format: +221XXXXXXXXX)", required = true, example = "+221771234567") @PathVariable String numeroTelephone) {
    Client client = serviceClient.findByNumeroTelephone(numeroTelephone);
    ReponseClient reponse = mapToReponseClient(client);
    return ResponseEntity.ok(reponse);
  }

  /**
   * GET /api/clients/email/{email} - Chercher par email
   * [PRIORITY: P0 - CRITICAL]
   */
  @GetMapping("/email/{email}")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT') or @securityService.isEmailSelf(#email)")
  @Operation(summary = "Chercher un client par email", description = "Récupère un client en utilisant son adresse email comme clé de recherche")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Client trouvé", content = @Content(schema = @Schema(implementation = ReponseClient.class))),
      @ApiResponse(responseCode = "404", description = "Aucun client trouvé avec cet email")
  })
  public ResponseEntity<ReponseClient> findByEmail(
      @Parameter(description = "Adresse email", required = true) @PathVariable String email) {
    Client client = serviceClient.findByEmail(email);
    ReponseClient reponse = mapToReponseClient(client);
    return ResponseEntity.ok(reponse);
  }

  /**
   * POST /api/clients - Créer un nouveau client
   * [PRIORITY: P0 - CRITICAL]
   */
  @PostMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
  @Operation(summary = "Créer un nouveau client", description = "Crée un nouveau compte client avec les informations de base")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Client créé avec succès", content = @Content(schema = @Schema(implementation = ReponseClient.class))),
      @ApiResponse(responseCode = "400", description = "Données invalides"),
      @ApiResponse(responseCode = "409", description = "Email ou téléphone déjà utilisé")
  })
  public ResponseEntity<ReponseClient> createClient(
      @Valid @RequestBody RequeteCreationClient request) {
    try {
      Client newClient = serviceClient.creerClient(request);
      ReponseClient reponse = mapToReponseClient(newClient);
      return ResponseEntity.status(HttpStatus.CREATED).body(reponse);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Erreur lors de la création: " + e.getMessage());
    }
  }

  /**
   * PUT /api/clients/{id} - Modifier un client
   * [PRIORITY: P0 - CRITICAL]
   */
  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN') or @securityService.isClientSelf(#id)")
  @Operation(summary = "Modifier les informations d'un client", description = "Met à jour les informations personnelles d'un client existant")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Client modifié avec succès", content = @Content(schema = @Schema(implementation = ReponseClient.class))),
      @ApiResponse(responseCode = "404", description = "Client non trouvé"),
      @ApiResponse(responseCode = "400", description = "Données invalides"),
      @ApiResponse(responseCode = "409", description = "Email ou téléphone déjà utilisé")
  })
  public ResponseEntity<ReponseClient> updateClient(
      @Parameter(description = "ID du client", required = true) @PathVariable Long id,
      @Valid @RequestBody RequeteModificationClient request) {
    try {
      Client updatedClient = serviceClient.modifierClient(id, request);
      ReponseClient reponse = mapToReponseClient(updatedClient);
      return ResponseEntity.ok(reponse);
    } catch (ExceptionRessourceNonTrouvee e) {
      return ResponseEntity.notFound().build();
    }
  }

  /**
   * DELETE /api/clients/{id} - Supprimer un client
   * [PRIORITY: P0 - CRITICAL]
   */
  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Supprimer (désactiver) un client", description = "Désactive un compte client (soft delete). Le client ne pourra plus accéder à son compte")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Client supprimé avec succès"),
      @ApiResponse(responseCode = "404", description = "Client non trouvé"),
      @ApiResponse(responseCode = "400", description = "Impossible de supprimer ce client")
  })
  public ResponseEntity<Void> deleteClient(
      @Parameter(description = "ID du client à supprimer", required = true) @PathVariable Long id) {
    try {
      serviceClient.supprimerClient(id);
      return ResponseEntity.noContent().build();
    } catch (ExceptionRessourceNonTrouvee e) {
      return ResponseEntity.notFound().build();
    }
  }

  /**
   * PATCH /api/clients/{id}/activate - Activer/Désactiver un client
   * [PRIORITY: P1 - HIGH]
   */
  @PatchMapping("/{id}/activate")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Activer/Désactiver un compte client", description = "Active ou désactive un compte client selon le booléen fourni")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Client activé/désactivé avec succès", content = @Content(schema = @Schema(implementation = ReponseClient.class))),
      @ApiResponse(responseCode = "404", description = "Client non trouvé")
  })
  public ResponseEntity<ReponseClient> toggleActive(
      @Parameter(description = "ID du client", required = true) @PathVariable Long id,
      @Parameter(description = "État actif (true/false)") @RequestParam Boolean actif) {
    Client updatedClient = serviceClient.toggleActive(id, actif);
    ReponseClient reponse = mapToReponseClient(updatedClient);
    return ResponseEntity.ok(reponse);
  }

  /**
   * PATCH /api/clients/{id}/verify - Marquer comme vérifié
   * [PRIORITY: P1 - HIGH]
   */
  @PatchMapping("/{id}/verify")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
  @Operation(summary = "Marquer un client comme vérifié", description = "Valide l'identité d'un client et le marque comme vérifié dans le système")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Client marqué comme vérifié", content = @Content(schema = @Schema(implementation = ReponseClient.class))),
      @ApiResponse(responseCode = "404", description = "Client non trouvé")
  })
  public ResponseEntity<ReponseClient> verifyClient(
      @Parameter(description = "ID du client à vérifier", required = true) @PathVariable Long id) {
    Client updatedClient = serviceClient.verifyClient(id);
    ReponseClient reponse = mapToReponseClient(updatedClient);
    return ResponseEntity.ok(reponse);
  }

  // ====================================================================
  // PROFIL PERSONNEL DU CLIENT (endpoints existants)
  // ====================================================================

  /**
   * Obtenir le profil du client connecté
   */
  @GetMapping("/profile")
  @PreAuthorize("hasRole('CLIENT')")
  @Operation(summary = "Obtenir mon profil", description = "Récupère les informations complètes du profil du client connecté",
      tags = {"Client Profile"})
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Profil récupéré avec succès", content = @Content(schema = @Schema(implementation = ReponseClient.class))),
      @ApiResponse(responseCode = "401", description = "Non authentifié")
  })
  public ResponseEntity<ReponseClient> getProfile() {
    Client client = (Client) serviceAuthentification.getUtilisateurCourant();
    ReponseClient reponse = mapToReponseClient(client);
    return ResponseEntity.ok(reponse);
  }

  /**
   * Modifier le profil client
   */
  @PutMapping("/profile")
  @PreAuthorize("hasRole('CLIENT')")
  @Operation(summary = "Modifier mon profil", description = "Met à jour les informations personnelles du client connecté",
      tags = {"Client Profile"})
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Profil modifié avec succès", content = @Content(schema = @Schema(implementation = ReponseClient.class))),
      @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content(schema = @Schema(example = "{\"timestamp\":\"2026-01-17T19:21:48.567Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"Les données fournies ne respectent pas les contraintes de validation\",\"validationErrors\":{\"email\":\"Format d'email invalide\"},\"type\":\"VALIDATION_ERROR\"}"))),
      @ApiResponse(responseCode = "409", description = "Email déjà utilisé", content = @Content(schema = @Schema(example = "{\"timestamp\":\"2026-01-17T19:21:48.567Z\",\"status\":409,\"error\":\"Conflict\",\"message\":\"Cet email est déjà utilisé\",\"type\":\"BUSINESS_VALIDATION_ERROR\"}"))),
      @ApiResponse(responseCode = "401", description = "Non authentifié")
  })
  public ResponseEntity<?> updateProfile(@Valid @RequestBody RequeteModificationProfilClient request) {
    try {
      Client client = (Client) serviceAuthentification.getUtilisateurCourant();
      Client updatedClient = serviceClient.modifierProfil(client, request);
      ReponseClient reponse = mapToReponseClient(updatedClient);
      return ResponseEntity.ok(reponse);
    } catch (IllegalArgumentException e) {
      // Déterminer le type d'erreur
      HttpStatus status = HttpStatus.BAD_REQUEST;
      String message = e.getMessage();

      if (message.contains("déjà utilisé") || message.contains("existe déjà")) {
        status = HttpStatus.CONFLICT; // 409
      }

      Map<String, Object> errorResponse = new HashMap<>();
      errorResponse.put("timestamp", LocalDateTime.now());
      errorResponse.put("status", status.value());
      errorResponse.put("error", status.getReasonPhrase());
      errorResponse.put("message", message);
      errorResponse.put("type", "BUSINESS_VALIDATION_ERROR");
      return ResponseEntity.status(status).body(errorResponse);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
          "timestamp", LocalDateTime.now(),
          "status", 500,
          "error", "Internal Server Error",
          "message", "Une erreur inattendue s'est produite",
          "type", "INTERNAL_ERROR"
      ));
    }
  }

  // ====================================================================
  // ENDPOINTS ADRESSES POUR LE PROFIL CLIENT (sans {clientId})
  // ====================================================================

  /**
   * GET /api/clients/adresses - Mes adresses (profil client)
   */
  @GetMapping("/adresses")
  @PreAuthorize("hasRole('CLIENT')")
  @Operation(summary = "Mes adresses", description = "Récupère toutes les adresses du client connecté",
      tags = {"Client Addresses"})
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Liste des adresses récupérée", content = @Content(schema = @Schema(type = "array", implementation = ReponseAdresse.class))),
      @ApiResponse(responseCode = "401", description = "Non authentifié")
  })
  public ResponseEntity<List<ReponseAdresse>> getMyAddresses() {
    Client client = (Client) serviceAuthentification.getUtilisateurCourant();
    List<ReponseAdresse> reponses = client.getAdresses().stream()
        .map(this::mapToReponseAdresse)
        .collect(Collectors.toList());
    return ResponseEntity.ok(reponses);
  }

  /**
   * POST /api/clients/adresses - Ajouter une adresse (profil client)
   */
  @PostMapping("/adresses")
  @PreAuthorize("hasRole('CLIENT')")
  @Operation(summary = "Ajouter une adresse", description = "Ajoute une nouvelle adresse au profil du client connecté",
      tags = {"Client Addresses"})
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Adresse ajoutée avec succès", content = @Content(schema = @Schema(implementation = ReponseAdresse.class))),
      @ApiResponse(responseCode = "400", description = "Données invalides"),
      @ApiResponse(responseCode = "401", description = "Non authentifié")
  })
  public ResponseEntity<ReponseAdresse> addMyAddress(@Valid @RequestBody RequeteAjoutAdresse request) {
    Client client = (Client) serviceAuthentification.getUtilisateurCourant();
    Adresse adresse = serviceClient.ajouterAdresse(client, request);
    ReponseAdresse reponse = mapToReponseAdresse(adresse);
    return ResponseEntity.status(HttpStatus.CREATED).body(reponse);
  }

  /**
   * PUT /api/clients/adresses/{id} - Modifier une adresse (profil client)
   */
  @PutMapping("/adresses/{id}")
  @PreAuthorize("hasRole('CLIENT')")
  @Operation(summary = "Modifier une adresse", description = "Modifie une adresse existante du client connecté",
      tags = {"Client Addresses"})
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Adresse modifiée avec succès", content = @Content(schema = @Schema(implementation = ReponseAdresse.class))),
      @ApiResponse(responseCode = "400", description = "Données invalides"),
      @ApiResponse(responseCode = "401", description = "Non authentifié"),
      @ApiResponse(responseCode = "404", description = "Adresse non trouvée")
  })
  public ResponseEntity<ReponseAdresse> updateMyAddress(
      @Parameter(description = "ID de l'adresse à modifier", required = true) @PathVariable Long id,
      @Valid @RequestBody RequeteUpdateAdresse request) {
    Client client = (Client) serviceAuthentification.getUtilisateurCourant();
    Adresse adresse = serviceClient.modifierAdresse(client, id, request);
    ReponseAdresse reponse = mapToReponseAdresse(adresse);
    return ResponseEntity.ok(reponse);
  }

  /**
   * DELETE /api/clients/adresses/{id} - Supprimer une adresse (profil client)
   */
  @DeleteMapping("/adresses/{id}")
  @PreAuthorize("hasRole('CLIENT')")
  @Operation(summary = "Supprimer une adresse", description = "Supprime une adresse du client connecté",
      tags = {"Client Addresses"})
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Adresse supprimée avec succès"),
      @ApiResponse(responseCode = "401", description = "Non authentifié"),
      @ApiResponse(responseCode = "404", description = "Adresse non trouvée")
  })
  public ResponseEntity<Void> deleteMyAddress(
      @Parameter(description = "ID de l'adresse à supprimer", required = true) @PathVariable Long id) {
    Client client = (Client) serviceAuthentification.getUtilisateurCourant();
    serviceClient.supprimerAdresse(client, id);
    return ResponseEntity.noContent().build();
  }

  /**
   * GESTION CONSOLIDÉE DES ADRESSES - UN SEUL ENDPOINT POUR TOUS LES CONTEXTES
   * Supporte : /me/adresses (profil) et /{clientId}/adresses (admin)
   */

  /**
   * Lister les adresses d'un client (profil ou admin)
   */
  @GetMapping("/{clientId}/adresses")
  @PreAuthorize("hasRole('CLIENT') or hasAnyRole('ADMIN', 'AGENT')")
  @Operation(
      summary = "Lister les adresses d'un client",
      description = "Récupère les adresses d'un client. Utilisez 'me' pour votre profil ou un ID numérique pour l'administration",
      tags = {"Client Addresses"}
  )
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Liste des adresses récupérée", content = @Content(schema = @Schema(type = "array", implementation = ReponseAdresse.class))),
      @ApiResponse(responseCode = "401", description = "Non authentifié"),
      @ApiResponse(responseCode = "403", description = "Accès non autorisé")
  })
  public ResponseEntity<List<ReponseAdresse>> getAddresses(
      @Parameter(description = "ID du client ('me' pour profil personnel)", example = "me")
      @PathVariable String clientId) {

    if ("me".equals(clientId)) {
      // Accès au profil personnel
      Client client = (Client) serviceAuthentification.getUtilisateurCourant();
      List<ReponseAdresse> reponses = client.getAdresses().stream()
          .map(this::mapToReponseAdresse)
          .collect(Collectors.toList());
      return ResponseEntity.ok(reponses);
    } else {
      // Accès admin/agent
      Long id = Long.parseLong(clientId);
      List<Adresse> adresses = serviceAdresse.getAddressesByClient(id);
      List<ReponseAdresse> response = adresses.stream()
          .map(ReponseAdresse::fromEntity)
          .collect(Collectors.toList());
      return ResponseEntity.ok(response);
    }
  }

  /**
   * Ajouter une adresse à un client (profil ou admin)
   */
  @PostMapping("/{clientId}/adresses")
  @PreAuthorize("hasRole('CLIENT') or hasRole('ADMIN')")
  @Operation(
      summary = "Ajouter une adresse à un client",
      description = "Ajoute une nouvelle adresse. Utilisez 'me' pour votre profil ou un ID numérique pour l'administration",
      tags = {"Client Addresses"}
  )
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Adresse ajoutée avec succès", content = @Content(schema = @Schema(implementation = ReponseAdresse.class))),
      @ApiResponse(responseCode = "400", description = "Données invalides"),
      @ApiResponse(responseCode = "401", description = "Non authentifié"),
      @ApiResponse(responseCode = "403", description = "Accès non autorisé")
  })
  public ResponseEntity<ReponseAdresse> addAddress(
      @Parameter(description = "ID du client ('me' pour profil personnel)", example = "me")
      @PathVariable String clientId,
      @Valid @RequestBody RequeteAjoutAdresse request) {

    if ("me".equals(clientId)) {
      // Ajout au profil personnel
      Client client = (Client) serviceAuthentification.getUtilisateurCourant();
      Adresse adresse = serviceClient.ajouterAdresse(client, request);
      ReponseAdresse reponse = mapToReponseAdresse(adresse);
      return ResponseEntity.ok(reponse);
    } else {
      // Ajout par admin
      Long id = Long.parseLong(clientId);
      Adresse adresse = serviceAdresse.create(id, request);
      return ResponseEntity.status(HttpStatus.CREATED)
          .body(ReponseAdresse.fromEntity(adresse));
    }
  }

  /**
   * Modifier une adresse d'un client (profil ou admin)
   */
  @PutMapping("/{clientId}/adresses/{adresseId}")
  @PreAuthorize("hasRole('CLIENT') or hasRole('ADMIN')")
  @Operation(
      summary = "Modifier une adresse d'un client",
      description = "Modifie une adresse existante. Utilisez 'me' pour votre profil ou un ID numérique pour l'administration",
      tags = {"Client Addresses"}
  )
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Adresse modifiée avec succès", content = @Content(schema = @Schema(implementation = ReponseAdresse.class))),
      @ApiResponse(responseCode = "400", description = "Données invalides"),
      @ApiResponse(responseCode = "401", description = "Non authentifié"),
      @ApiResponse(responseCode = "403", description = "Accès non autorisé"),
      @ApiResponse(responseCode = "404", description = "Adresse non trouvée")
  })
  public ResponseEntity<ReponseAdresse> updateAddress(
      @Parameter(description = "ID du client ('me' pour profil personnel)", example = "me")
      @PathVariable String clientId,
      @Parameter(description = "ID de l'adresse à modifier", required = true)
      @PathVariable Long adresseId,
      @Valid @RequestBody RequeteUpdateAdresse request) {

    if ("me".equals(clientId)) {
      // Modification du profil personnel
      Client client = (Client) serviceAuthentification.getUtilisateurCourant();
      Adresse adresse = serviceClient.modifierAdresse(client, adresseId, request);
      ReponseAdresse reponse = mapToReponseAdresse(adresse);
      return ResponseEntity.ok(reponse);
    } else {
      // Modification par admin
      Adresse adresse = serviceAdresse.update(adresseId, request);
      return ResponseEntity.ok(ReponseAdresse.fromEntity(adresse));
    }
  }

  /**
   * Supprimer une adresse d'un client (profil ou admin)
   */
  @DeleteMapping("/{clientId}/adresses/{adresseId}")
  @PreAuthorize("hasRole('CLIENT') or hasRole('ADMIN')")
  @Operation(
      summary = "Supprimer une adresse d'un client",
      description = "Supprime une adresse existante. Utilisez 'me' pour votre profil ou un ID numérique pour l'administration",
      tags = {"Client Addresses"}
  )
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Adresse supprimée avec succès"),
      @ApiResponse(responseCode = "401", description = "Non authentifié"),
      @ApiResponse(responseCode = "403", description = "Accès non autorisé"),
      @ApiResponse(responseCode = "404", description = "Adresse non trouvée")
  })
  public ResponseEntity<Void> deleteAddress(
      @Parameter(description = "ID du client ('me' pour profil personnel)", example = "me")
      @PathVariable String clientId,
      @Parameter(description = "ID de l'adresse à supprimer", required = true)
      @PathVariable Long adresseId) {

    if ("me".equals(clientId)) {
      // Suppression du profil personnel
      Client client = (Client) serviceAuthentification.getUtilisateurCourant();
      serviceClient.supprimerAdresse(client, adresseId);
      return ResponseEntity.noContent().build();
    } else {
      // Suppression par admin
      serviceAdresse.delete(adresseId);
      return ResponseEntity.noContent().build();
    }
  }

  // ====================================================================
  // ENDPOINTS CONSOLIDÉS - PLUS D'ENDPOINTS DUPLIQUÉS
  // ====================================================================

  // Les anciens endpoints dupliqués ont été supprimés et consolidés
  // dans les méthodes ci-dessus avec le pattern /{clientId}/adresses

  // ====================================================================
  // Méthodes utilitaires de mapping
  // ====================================================================

  private ReponseClient mapToReponseClient(Client client) {
    return new ReponseClient(
        client.getId().toString(),
        client.getNomComplet(),
        client.getEmail(),
        client.getNumeroTelephone(),
        client.getPhotoUrl(),
        client.getEstVerifie(),
        client.getLanguePreferee(),
        client.getPreferenceNotifications(),
        client.getNombreReservations(),
        client.getMontantTotalDepense(),
        client.getClientDepuis(),
        client.getNoteMoyenne(),
        client.getPreferencesContact(),
        client.getDateCreation(),
        client.getDateModification(),
        client.getDateDerniereConnexion(),
        client.getAdresses().stream()
            .map(this::mapToReponseAdresse)
            .collect(Collectors.toList()));
  }

  private ReponseAdresse mapToReponseAdresse(Adresse adresse) {
    return new ReponseAdresse(
        adresse.getId(),
        adresse.getLibelle(),
        adresse.getLatitude(),
        adresse.getLongitude(),
        adresse.getDetails(),
        adresse.getVille(),
        adresse.getQuartier(),
        adresse.getRue(),
        adresse.getEstPrincipale(),
        adresse.getInstructionsSupplementaires(),
        adresse.getDateCreation(),
        adresse.getDateModification());
  }
}
