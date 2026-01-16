
package malick.devweb.sett_back.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import malick.devweb.sett_back.core.abstractClasse.UtilisateurAbstrait;
import malick.devweb.sett_back.dto.reponses.ReponseAuthentification;
import malick.devweb.sett_back.dto.requetes.RequeteAuthentification;
import malick.devweb.sett_back.dto.requetes.RequeteDemandeOTP;
import malick.devweb.sett_back.repository.UtilisateurRepository;
import malick.devweb.sett_back.service.ServiceAuthentification;
import malick.devweb.sett_back.service.ServiceOTP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Endpoints pour la gestion de l'authentification OTP-based avec JWT")
public class ControleurAuthentification {

  @Autowired
  private ServiceAuthentification serviceAuthentification;

  @Autowired
  private ServiceOTP serviceOTP;

  @Autowired
  private UtilisateurRepository utilisateurRepository;

  /**
   * Trouve un utilisateur par email ou numéro de téléphone
   */
  private Optional<UtilisateurAbstrait> findUtilisateurByIdentifiant(String identifiant) {
    // Vérifier si c'est un email (contient @)
    if (identifiant.contains("@")) {
      return utilisateurRepository.findByEmail(identifiant);
    } else {
      // Sinon, c'est un numéro de téléphone
      return utilisateurRepository.findByNumeroTelephone(identifiant);
    }
  }

  /**
   * Demande un OTP pour l'authentification
   */
  @Operation(summary = "Demander un OTP", description = "Envoie un code OTP (One-Time Password) par SMS/Email pour l'authentification. Le code expire après 5 minutes.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "OTP envoyé avec succès", content = @Content(mediaType = "application/json", schema = @Schema(example = "OTP envoyé avec succès"))),
      @ApiResponse(responseCode = "400", description = "Erreur: Utilisateur non trouvé ou erreur d'envoi", content = @Content(mediaType = "application/json", schema = @Schema(example = "Utilisateur non trouvé")))
  })
  @PostMapping("/request-otp")
  public ResponseEntity<String> demanderOTP(
      @RequestBody RequeteDemandeOTP requete) {
    try {
      // Récupérer l'utilisateur par email ou numéro de téléphone
      Optional<UtilisateurAbstrait> utilisateurOpt = findUtilisateurByIdentifiant(requete.getIdentifiant());
      if (!utilisateurOpt.isPresent()) {
        return ResponseEntity.badRequest().body("Utilisateur non trouvé");
      }

      UtilisateurAbstrait utilisateur = utilisateurOpt.get();
      serviceOTP.envoyerOTP(utilisateur.getNumeroTelephone(), "AUTHENTIFICATION");
      return ResponseEntity.ok("OTP envoyé avec succès");
    } catch (Exception e) {
      return ResponseEntity.badRequest().body("Erreur lors de l'envoi de l'OTP: " + e.getMessage());
    }
  }

  /**
   * Authentifie un utilisateur avec OTP
   */
  @Operation(summary = "S'authentifier avec OTP", description = "Authentifie un utilisateur en vérifiant son identifiant et le code OTP. Retourne un JWT access token et un refresh token.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Authentification réussie", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ReponseAuthentification.class))),
      @ApiResponse(responseCode = "400", description = "Code OTP invalide ou expiré", content = @Content(mediaType = "application/json", schema = @Schema(example = "Code OTP invalide ou expiré"))),
      @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé", content = @Content(mediaType = "application/json", schema = @Schema(example = "Utilisateur non trouvé")))
  })
  @PostMapping("/login")
  public ResponseEntity<ReponseAuthentification> authentifier(
      @RequestBody RequeteAuthentification requete) {
    ReponseAuthentification reponse = serviceAuthentification.authentifier(requete);
    return ResponseEntity.ok(reponse);
  }

  /**
   * Rafraîchit le token d'accès
   */
  @Operation(summary = "Rafraîchir le token d'accès", description = "Utilise un refresh token valide pour obtenir un nouveau access token sans se réauthentifier. Le refresh token reste valide.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Token rafraîchi avec succès", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ReponseAuthentification.class))),
      @ApiResponse(responseCode = "400", description = "Refresh token invalide ou expiré", content = @Content(mediaType = "application/json", schema = @Schema(example = "Refresh token invalide")))
  })
  @PostMapping("/refresh")
  public ResponseEntity<ReponseAuthentification> rafraichirToken(
      @Parameter(required = true, description = "Le refresh token valide reçu lors de la connexion") @RequestParam String refreshToken) {
    ReponseAuthentification reponse = serviceAuthentification.rafraichirToken(refreshToken);
    return ResponseEntity.ok(reponse);
  }

  /**
   * Déconnecte l'utilisateur
   */
  @Operation(summary = "Se déconnecter", description = "Invalide la session de l'utilisateur en nettoyant le contexte de sécurité. Le token devient invalide après cette action.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Déconnexion réussie", content = @Content(mediaType = "application/json", schema = @Schema(example = "Déconnexion réussie"))),
      @ApiResponse(responseCode = "401", description = "Token manquant ou invalide", content = @Content(mediaType = "application/json", schema = @Schema(example = "Utilisateur non authentifié")))
  })
  @PostMapping("/logout")
  public ResponseEntity<String> deconnecter() {
    serviceAuthentification.deconnecter();
    return ResponseEntity.ok("Déconnexion réussie");
  }
}
