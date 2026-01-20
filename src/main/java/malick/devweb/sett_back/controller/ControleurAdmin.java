package malick.devweb.sett_back.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import malick.devweb.sett_back.dto.reponses.ReponseAdmin;
import malick.devweb.sett_back.dto.requetes.RequeteCreationAdmin;
import malick.devweb.sett_back.service.ServiceAdmin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.UUID;

@RestController
@RequestMapping("/api/admins")
@RequiredArgsConstructor
@Slf4j
public class ControleurAdmin {

  private final ServiceAdmin serviceAdmin;

  /**
   * GET /api/admins - Lister tous les administrateurs
   */
  @GetMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Page<ReponseAdmin>> getAllAdmins(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(required = false) String searchTerm,
      Pageable pageable) {

    Page<ReponseAdmin> admins = serviceAdmin.getAllAdmins(pageable, searchTerm);
    return ResponseEntity.ok(admins);
  }

  /**
   * GET /api/admins/{id} - Récupérer un administrateur
   */
  @GetMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ReponseAdmin> getAdminById(@PathVariable String id) {
    UUID uuid = UUID.fromString(id);
    ReponseAdmin admin = serviceAdmin.getAdminById(uuid);
    return ResponseEntity.ok(admin);
  }

  /**
   * POST /api/admins - Créer un administrateur
   */
  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ReponseAdmin> createAdmin(@Valid @RequestBody RequeteCreationAdmin request) {
    ReponseAdmin admin = serviceAdmin.createAdmin(request);
    return ResponseEntity.status(201).body(admin);
  }

  /**
   * PUT /api/admins/{id} - Modifier un administrateur
   */
  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ReponseAdmin> updateAdmin(
      @PathVariable String id,
      @Valid @RequestBody RequeteCreationAdmin request) {

    UUID uuid = UUID.fromString(id);
    ReponseAdmin admin = serviceAdmin.updateAdmin(uuid, request);
    return ResponseEntity.ok(admin);
  }

  /**
   * DELETE /api/admins/{id} - Supprimer un administrateur
   */
  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Void> deleteAdmin(@PathVariable String id) {
    UUID uuid = UUID.fromString(id);
    serviceAdmin.deleteAdmin(uuid);
    return ResponseEntity.noContent().build();
  }
}
