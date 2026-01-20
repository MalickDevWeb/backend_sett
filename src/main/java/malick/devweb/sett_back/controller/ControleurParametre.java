package malick.devweb.sett_back.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import malick.devweb.sett_back.dto.reponses.ReponseParametre;
import malick.devweb.sett_back.dto.requetes.RequeteCreationParametre;
import malick.devweb.sett_back.entity.enums.GroupeParametreEnum;
import malick.devweb.sett_back.entity.enums.TypeParametreEnum;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/parameters")
@RequiredArgsConstructor
@Slf4j
public class ControleurParametre {

  /**
   * GET /api/parameters - Lister tous les paramètres
   */
  @GetMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<List<ReponseParametre>> getAllParameters() {
    // TODO: Implémenter avec le vrai service
    List<ReponseParametre> parameters = Arrays.asList(
        new ReponseParametre("TAUX_COMMISSION_AGENT", "15.0", TypeParametreEnum.DOUBLE, GroupeParametreEnum.PAIEMENT,
            "Taux de commission des agents (%)"),
        new ReponseParametre("DELAI_EXPIRATION_RESERVATION", "24", TypeParametreEnum.INTEGER,
            GroupeParametreEnum.RESERVATION,
            "Délai expiration réservation (heures)"));
    return ResponseEntity.ok(parameters);
  }

  /**
   * GET /api/parameters/{cle} - Récupérer un paramètre spécifique
   */
  @GetMapping("/{cle}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ReponseParametre> getParameter(@PathVariable String cle) {
    // TODO: Implémenter avec le vrai service
    ReponseParametre param = new ReponseParametre(cle, "default", TypeParametreEnum.STRING, GroupeParametreEnum.GENERAL,
        "Paramètre " + cle);
    return ResponseEntity.ok(param);
  }

  /**
   * POST /api/parameters - Créer un paramètre
   */
  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ReponseParametre> createParameter(@Valid @RequestBody RequeteCreationParametre request) {
    // TODO: Implémenter avec le vrai service
    ReponseParametre param = new ReponseParametre(request.getCle(), request.getValeur(),
        request.getType(), request.getGroupe(), request.getDescription());
    return ResponseEntity.status(201).body(param);
  }

  /**
   * PUT /api/parameters/{cle} - Modifier un paramètre
   */
  @PutMapping("/{cle}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ReponseParametre> updateParameter(@PathVariable String cle,
      @Valid @RequestBody RequeteCreationParametre request) {
    // TODO: Implémenter avec le vrai service
    ReponseParametre param = new ReponseParametre(cle, request.getValeur(),
        request.getType(), request.getGroupe(), request.getDescription());
    return ResponseEntity.ok(param);
  }

  /**
   * DELETE /api/parameters/{cle} - Supprimer un paramètre
   */
  @DeleteMapping("/{cle}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Void> deleteParameter(@PathVariable String cle) {
    // TODO: Implémenter avec le vrai service
    return ResponseEntity.noContent().build();
  }

  /**
   * GET /api/parameters/category/{categorie} - Paramètres par catégorie
   */
  @GetMapping("/category/{categorie}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<List<ReponseParametre>> getParametersByCategory(@PathVariable String categorie) {
    // TODO: Implémenter avec le vrai service
    GroupeParametreEnum groupe = GroupeParametreEnum.valueOf(categorie.toUpperCase());
    List<ReponseParametre> parameters = Arrays.asList(
        new ReponseParametre("PARAM_" + categorie, "value", TypeParametreEnum.STRING, groupe,
            "Paramètre de catégorie " + categorie));
    return ResponseEntity.ok(parameters);
  }
}
