# 🛠️ Guide de Codage - Patterns d'Implémentation

> Patterns et bonnes pratiques pour implémenter les endpoints

---

## 📦 Structure Standard d'un Endpoint

### 1. Créer le Service

```java
// ServiceNomEntite.java
@Service
@Transactional
public class ServiceClient {

    @Autowired
    private RepositoryClient repositoryClient;

    @Autowired
    private RepositoryAdresse repositoryAdresse;

    // ============ READ ============

    public Page<Client> getAll(Pageable pageable, Optional<String> searchTerm) {
        if (searchTerm.isPresent()) {
            String term = "%" + searchTerm.get() + "%";
            return repositoryClient.findByNomCompletLikeOrEmailLikeOrNumeroTelephoneLike(
                term, term, term, pageable
            );
        }
        return repositoryClient.findAll(pageable);
    }

    public Client getById(Long id) {
        return repositoryClient.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Client", "id", id));
    }

    public Client getByNumeroTelephone(String numeroTelephone) {
        return repositoryClient.findByNumeroTelephone(numeroTelephone)
            .orElseThrow(() -> new ResourceNotFoundException("Client", "numeroTelephone", numeroTelephone));
    }

    // ============ CREATE ============

    public Client create(RequeteCreationClient requete) {
        // Vérifier si le numéro existe déjà
        if (repositoryClient.existsByNumeroTelephone(requete.getNumeroTelephone())) {
            throw new BadRequestException("Un client avec ce numéro existe déjà");
        }

        Client client = new Client(
            requete.getNumeroTelephone(),
            requete.getNomComplet()
        );
        client.setEmail(requete.getEmail());

        return repositoryClient.save(client);
    }

    // ============ UPDATE ============

    public Client update(Long id, RequeteUpdateClient requete) {
        Client client = getById(id);

        // Vérifier le numéro si modifié
        if (!client.getNumeroTelephone().equals(requete.getNumeroTelephone())) {
            if (repositoryClient.existsByNumeroTelephone(requete.getNumeroTelephone())) {
                throw new BadRequestException("Ce numéro est déjà utilisé");
            }
            client.setNumeroTelephone(requete.getNumeroTelephone());
        }

        if (requete.getNomComplet() != null) {
            client.setNomComplet(requete.getNomComplet());
        }
        if (requete.getEmail() != null) {
            client.setEmail(requete.getEmail());
        }

        return repositoryClient.save(client);
    }

    // ============ DELETE ============

    public void delete(Long id) {
        Client client = getById(id);

        // Vérifier les réservations actives
        if (!client.getReservations().isEmpty()) {
            boolean hasActive = client.getReservations().stream()
                .anyMatch(r -> !r.getStatut().equals("TERMINEE") &&
                              !r.getStatut().equals("ANNULEE"));
            if (hasActive) {
                throw new BadRequestException("Ce client a des réservations actives");
            }
        }

        // Désactiver au lieu de supprimer
        client.setEstActif(false);
        repositoryClient.save(client);
    }

    public void toggleActive(Long id, Boolean actif) {
        Client client = getById(id);
        client.setEstActif(actif);
        repositoryClient.save(client);
    }

    public void verify(Long id) {
        Client client = getById(id);
        client.setEstVerifie(true);
        repositoryClient.save(client);
    }
}
```

### 2. Créer le DTO - Requête

```java
// RequeteCreationClient.java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequeteCreationClient {

    @NotBlank(message = "Le numéro de téléphone est obligatoire")
    @Pattern(regexp = "^\\d{7,15}$", message = "Format de téléphone invalide")
    @Schema(description = "Numéro de téléphone unique du client", example = "221771234567")
    private String numeroTelephone;

    @NotBlank(message = "Le nom complet est obligatoire")
    @Length(min = 2, max = 100, message = "Le nom doit avoir entre 2 et 100 caractères")
    @Schema(description = "Nom complet du client", example = "John Doe")
    private String nomComplet;

    @Email(message = "Format d'email invalide")
    @Schema(description = "Email du client", example = "john@example.com")
    private String email;
}
```

### 3. Créer le DTO - Réponse

```java
// ReponseClient.java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "Client", description = "Informations d'un client")
public class ReponseClient {

    @Schema(description = "ID unique du client", example = "1")
    private Long id;

    @Schema(description = "Numéro de téléphone", example = "221771234567")
    private String numeroTelephone;

    @Schema(description = "Nom complet", example = "John Doe")
    private String nomComplet;

    @Schema(description = "Email", example = "john@example.com")
    private String email;

    @Schema(description = "Compte actif", example = "true")
    private Boolean estActif;

    @Schema(description = "Email vérifié", example = "false")
    private Boolean estVerifie;

    @Schema(description = "Date de création", example = "2026-01-16T10:30:00")
    private LocalDateTime dateCreation;

    // Mapper depuis l'entité
    public static ReponseClient fromEntity(Client client) {
        ReponseClient response = new ReponseClient();
        response.setId(client.getId());
        response.setNumeroTelephone(client.getNumeroTelephone());
        response.setNomComplet(client.getNomComplet());
        response.setEmail(client.getEmail());
        response.setEstActif(client.getEstActif());
        response.setEstVerifie(client.getEstVerifie());
        response.setDateCreation(client.getDateCreation());
        return response;
    }
}
```

### 4. Créer le Controller

```java
// ControleurClient.java
@RestController
@RequestMapping("/api/clients")
@Tag(name = "Clients", description = "Gestion des clients")
public class ControleurClient {

    @Autowired
    private ServiceClient serviceClient;

    // ============ GET ALL ============

    @GetMapping
    @Operation(
        summary = "Lister les clients",
        description = "Récupère la liste paginée de tous les clients avec filtrage optionnel"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Liste des clients récupérée"),
        @ApiResponse(responseCode = "400", description = "Erreur de pagination"),
        @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    public ResponseEntity<Page<ReponseClient>> getAll(
        @ParameterObject Pageable pageable,
        @RequestParam(required = false) String searchTerm
    ) {
        Page<Client> clients = serviceClient.getAll(pageable, Optional.ofNullable(searchTerm));
        Page<ReponseClient> response = clients.map(ReponseClient::fromEntity);
        return ResponseEntity.ok(response);
    }

    // ============ GET BY ID ============

    @GetMapping("/{id}")
    @Operation(
        summary = "Récupérer un client",
        description = "Récupère les détails d'un client spécifique par son ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Client trouvé"),
        @ApiResponse(responseCode = "404", description = "Client non trouvé"),
        @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    public ResponseEntity<ReponseClient> getById(
        @PathVariable @Positive Long id
    ) {
        Client client = serviceClient.getById(id);
        return ResponseEntity.ok(ReponseClient.fromEntity(client));
    }

    // ============ GET BY PHONE ============

    @GetMapping("/phone/{numeroTelephone}")
    @Operation(summary = "Chercher un client par téléphone")
    public ResponseEntity<ReponseClient> getByPhone(
        @PathVariable String numeroTelephone
    ) {
        Client client = serviceClient.getByNumeroTelephone(numeroTelephone);
        return ResponseEntity.ok(ReponseClient.fromEntity(client));
    }

    // ============ CREATE ============

    @PostMapping
    @Operation(
        summary = "Créer un client",
        description = "Créé un nouveau client avec les informations fournies"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Client créé"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "409", description = "Numéro de téléphone déjà utilisé"),
        @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    public ResponseEntity<ReponseClient> create(
        @Valid @RequestBody RequeteCreationClient requete
    ) {
        Client client = serviceClient.create(requete);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ReponseClient.fromEntity(client));
    }

    // ============ UPDATE ============

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un client")
    public ResponseEntity<ReponseClient> update(
        @PathVariable @Positive Long id,
        @Valid @RequestBody RequeteUpdateClient requete
    ) {
        Client client = serviceClient.update(id, requete);
        return ResponseEntity.ok(ReponseClient.fromEntity(client));
    }

    // ============ DELETE ============

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un client")
    public ResponseEntity<Void> delete(
        @PathVariable @Positive Long id
    ) {
        serviceClient.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ============ PATCH - TOGGLE ACTIVE ============

    @PatchMapping("/{id}/activate")
    @Operation(summary = "Activer/désactiver un client")
    public ResponseEntity<ReponseClient> toggleActive(
        @PathVariable @Positive Long id,
        @RequestBody Map<String, Boolean> body
    ) {
        Boolean estActif = body.get("estActif");
        serviceClient.toggleActive(id, estActif);
        Client client = serviceClient.getById(id);
        return ResponseEntity.ok(ReponseClient.fromEntity(client));
    }

    // ============ PATCH - VERIFY ============

    @PatchMapping("/{id}/verify")
    @Operation(summary = "Marquer un client comme vérifié")
    public ResponseEntity<ReponseClient> verify(
        @PathVariable @Positive Long id
    ) {
        serviceClient.verify(id);
        Client client = serviceClient.getById(id);
        return ResponseEntity.ok(ReponseClient.fromEntity(client));
    }
}
```

### 5. Créer le Repository

```java
// RepositoryClient.java
@Repository
public interface RepositoryClient extends JpaRepository<Client, Long> {

    Optional<Client> findByNumeroTelephone(String numeroTelephone);

    Optional<Client> findByEmail(String email);

    boolean existsByNumeroTelephone(String numeroTelephone);

    boolean existsByEmail(String email);

    Page<Client> findByNomCompletLikeOrEmailLikeOrNumeroTelephoneLike(
        String nomComplet,
        String email,
        String numeroTelephone,
        Pageable pageable
    );

    Page<Client> findByEstActifTrue(Pageable pageable);

    Page<Client> findByEstVerifieFalse(Pageable pageable);

    @Query("SELECT c FROM Client c WHERE c.estActif = true ORDER BY c.dateCreation DESC")
    Page<Client> findActiveClients(Pageable pageable);
}
```

---

## 📝 Template de DTOs

### Requête Création
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Validated
public class RequeteCreation${Entite} {
    @NotNull(message = "Le champ X est obligatoire")
    @Schema(description = "Description du champ", example = "exemple")
    private String champ;
}
```

### Requête Modification
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequeteUpdate${Entite} {
    @Schema(description = "Champ optionnel")
    private String champ;
}
```

### Réponse
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Description de l'entité")
public class Reponse${Entite} {
    @Schema(description = "ID unique", example = "1")
    private Long id;

    public static Reponse${Entite} fromEntity(${Entite} entity) {
        // Mapping
    }
}
```

---

## 🔐 Gestion des Erreurs

```java
// Exception personnalisée
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s non trouvé(e) avec %s='%s'", resourceName, fieldName, fieldValue));
    }
}

// Global Exception Handler
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleResourceNotFound(
        ResourceNotFoundException ex
    ) {
        Map<String, String> error = new HashMap<>();
        error.put("message", ex.getMessage());
        error.put("status", "404");
        error.put("timestamp", LocalDateTime.now().toString());
        return ResponseEntity.status(404).body(error);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(
        BadRequestException ex
    ) {
        Map<String, String> error = new HashMap<>();
        error.put("message", ex.getMessage());
        error.put("status", "400");
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
        MethodArgumentNotValidException ex
    ) {
        Map<String, Object> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            errors.put(error.getField(), error.getDefaultMessage())
        );
        return ResponseEntity.badRequest().body(errors);
    }
}
```

---

## ✅ Checklist d'Implémentation

- [ ] **Service**: Créer avec getAll, getById, create, update, delete
- [ ] **DTOs**: RequeteCreation, RequeteUpdate, Reponse
- [ ] **Controller**: Tous les endpoints avec @Operation
- [ ] **Repository**: Méthodes de recherche personnalisées
- [ ] **Validation**: @Valid, @NotNull, @Pattern, etc.
- [ ] **Swagger**: @Operation, @ApiResponse, @Schema sur tous les champs
- [ ] **Tests**: Tests unitaires pour le service
- [ ] **Docs**: README ou documentation dans le fichier

---

**Version**: 1.0.0
**Dernière mise à jour**: 16 janvier 2026
