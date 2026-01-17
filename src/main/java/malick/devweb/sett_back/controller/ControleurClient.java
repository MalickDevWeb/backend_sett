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
import java.util.List;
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
      @ApiResponse(responseCode = "400", description = "Données invalides"),
      @ApiResponse(responseCode = "401", description = "Non authentifié")
  })
  public ResponseEntity<ReponseClient> updateProfile(@Valid @RequestBody RequeteModificationClient request) {
    Client client = (Client) serviceAuthentification.getUtilisateurCourant();
    Client updatedClient = serviceClient.modifierProfil(client, request);
    ReponseClient reponse = mapToReponseClient(updatedClient);
    return ResponseEntity.ok(reponse);
  }

  /**
   * Ajouter une adresse
   */
  @PostMapping("/adresses")
  @PreAuthorize("hasRole('CLIENT')")
  @Operation(summary = "Ajouter une nouvelle adresse", description = "Ajoute une nouvelle adresse de livraison au profil du client connecté",
      tags = {"Client Addresses"})
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Adresse ajoutée avec succès", content = @Content(schema = @Schema(implementation = ReponseAdresse.class))),
      @ApiResponse(responseCode = "400", description = "Données invalides"),
      @ApiResponse(responseCode = "401", description = "Non authentifié")
  })
  public ResponseEntity<ReponseAdresse> addAddress(@Valid @RequestBody RequeteAjoutAdresse request) {
    Client client = (Client) serviceAuthentification.getUtilisateurCourant();
    Adresse adresse = serviceClient.ajouterAdresse(client, request);
    ReponseAdresse reponse = mapToReponseAdresse(adresse);
    return ResponseEntity.ok(reponse);
  }

  /**
   * Lister les adresses
   */
  @GetMapping("/adresses")
  @PreAuthorize("hasRole('CLIENT')")
  @Operation(summary = "Lister mes adresses", description = "Récupère la liste de toutes les adresses de livraison du client connecté",
      tags = {"Client Addresses"})
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Liste des adresses récupérée", content = @Content(schema = @Schema(type = "array", implementation = ReponseAdresse.class))),
      @ApiResponse(responseCode = "401", description = "Non authentifié")
  })
  public ResponseEntity<List<ReponseAdresse>> getAddresses() {
    Client client = (Client) serviceAuthentification.getUtilisateurCourant();
    List<ReponseAdresse> reponses = client.getAdresses().stream()
        .map(this::mapToReponseAdresse)
        .collect(Collectors.toList());
    return ResponseEntity.ok(reponses);
  }

  /**
   * Modifier une adresse
   */
  @PutMapping("/adresses/{id}")
  @PreAuthorize("hasRole('CLIENT')")
  @Operation(summary = "Modifier une de mes adresses")
  public ResponseEntity<ReponseAdresse> updateAddress(@PathVariable Long id,
      @Valid @RequestBody RequeteAjoutAdresse request) {
    Client client = (Client) serviceAuthentification.getUtilisateurCourant();
    Adresse adresse = serviceClient.modifierAdresse(client, id, request);
    ReponseAdresse reponse = mapToReponseAdresse(adresse);
    return ResponseEntity.ok(reponse);
  }

  /**
   * Supprimer une adresse
   */
  @DeleteMapping("/adresses/{id}")
  @PreAuthorize("hasRole('CLIENT')")
  @Operation(summary = "Supprimer une de mes adresses")
  public ResponseEntity<Void> deleteAddress(@PathVariable Long id) {
    Client client = (Client) serviceAuthentification.getUtilisateurCourant();
    serviceClient.supprimerAdresse(client, id);
    return ResponseEntity.noContent().build();
  }

  // ====================================================================
  // 1.2 ADRESSE MANAGEMENT - ENDPOINTS SOUS /api/clients/
  // ====================================================================

  /**
   * GET /api/clients/{clientId}/addresses - Lister toutes les adresses d'un client
   * [PRIORITY: P0 - CRITICAL]
   */
  @GetMapping("/{clientId}/addresses")
  @PreAuthorize("hasAnyRole('ADMIN', 'AGENT') or @securityService.isClientSelf(#clientId)")
  @Operation(
      summary = "Lister toutes les adresses d'un client",
      description = "Récupère la liste de toutes les adresses associées à un client spécifique"
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Liste des adresses récupérée"),
      @ApiResponse(responseCode = "404", description = "Client non trouvé"),
      @ApiResponse(responseCode = "401", description = "Non authentifié")
  })
  public ResponseEntity<List<ReponseAdresse>> getAddressesByClient(
      @Parameter(description = "ID du client", required = true) @PathVariable Long clientId
  ) {
      List<Adresse> adresses = serviceAdresse.getAddressesByClient(clientId);
      List<ReponseAdresse> response = adresses.stream()
          .map(ReponseAdresse::fromEntity)
          .collect(Collectors.toList());
      return ResponseEntity.ok(response);
  }

  /**
   * POST /api/clients/{clientId}/addresses - Ajouter une nouvelle adresse pour un client
   * [PRIORITY: P0 - CRITICAL]
   */
  @PostMapping("/{clientId}/addresses")
  @PreAuthorize("hasAnyRole('ADMIN') or @securityService.isClientSelf(#clientId)")
  @Operation(
      summary = "Ajouter une nouvelle adresse pour un client",
      description = "Crée une nouvelle adresse et l'associe à un client spécifique"
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "Adresse créée"),
      @ApiResponse(responseCode = "400", description = "Données invalides"),
      @ApiResponse(responseCode = "404", description = "Client non trouvé"),
      @ApiResponse(responseCode = "401", description = "Non authentifié")
  })
  public ResponseEntity<ReponseAdresse> createAddress(
      @Parameter(description = "ID du client", required = true) @PathVariable Long clientId,
      @Valid @RequestBody RequeteAjoutAdresse request
  ) {
      Adresse adresse = serviceAdresse.create(clientId, request);
      return ResponseEntity
          .status(HttpStatus.CREATED)
          .body(ReponseAdresse.fromEntity(adresse));
  }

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
