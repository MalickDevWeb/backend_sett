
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
import malick.devweb.sett_back.dto.requetes.RequeteInitAuthentification;
import malick.devweb.sett_back.repository.UtilisateurRepository;
import malick.devweb.sett_back.service.ServiceAuthentification;
import malick.devweb.sett_back.service.ServiceOTP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Authentification OTP-based avec JWT\n\n" +
    "**Flux d'authentification :**\n" +
    "1. `POST /se-connecter-creer` → Recevoir OTP\n" +
    "2. `POST /login` → Obtenir token JWT\n" +
    "3. Utiliser `Authorization: Bearer <token>`\n" +
    "4. `POST /refresh` → Renouveler token\n" +
    "5. `POST /logout` → Déconnexion\n\n" +
    "**Formats acceptés :**\n" +
    "- Téléphone : +221771234567\n" +
    "- Email : user@example.com\n\n" +
    "**Rôles automatiques :**\n" +
    "- Nouveaux clients → `CLIENT`\n" +
    "- Utilisateurs existants → Rôle actuel préservé")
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
   * Démarre le processus d'authentification (inscription ou connexion)
   * Envoie un OTP et crée automatiquement un compte si nécessaire
   */
  @Operation(summary = "Se connecter ou créer un compte", description = "Endpoint unifié pour la connexion et l'inscription. Envoie un code OTP par SMS et détecte automatiquement si l'utilisateur existe ou doit être créé.\n\n"
      +
      "**Fonctionnement automatique :**\n" +
      "1. Fournissez votre email OU numéro de téléphone\n" +
      "2. Le système détecte si vous avez déjà un compte\n" +
      "3. Recevez un OTP par SMS\n" +
      "4. Utilisez l'OTP dans `/login` pour finaliser\n\n" +
      "**Pour les comptes existants :**\n" +
      "- Connexion normale avec OTP\n\n" +
      "**Pour les nouveaux comptes :**\n" +
      "- Création automatique lors de la validation OTP\n" +
      "- Email temporaire généré si téléphone fourni\n" +
      "- Numéro temporaire généré si email fourni\n\n" +
      "**Formats acceptés :**\n" +
      "- Téléphone : +221771234567\n" +
      "- Email : user@example.com")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "OTP envoyé avec succès",
                   content = @Content(mediaType = "application/json",
                   schema = @Schema(description = "Message de confirmation",
                   example = "OTP envoyé pour créer votre nouveau compte (ou connexion à votre compte existant)"))),
      @ApiResponse(responseCode = "400", description = "Format d'identifiant invalide",
                   content = @Content(mediaType = "application/json",
                   schema = @Schema(example = "Format d'identifiant invalide. Utilisez un email (xxx@xxx.xxx) ou un numéro sénégalais (+221xxxxxxxxx)")))
  })
  @PostMapping("/se-connecter-creer")
  public ResponseEntity<String> demarrerAuthentification(
      @Valid @RequestBody RequeteInitAuthentification requete) {
    try {
      if (!requete.isValide()) {
        return ResponseEntity.badRequest().body(
            "Format d'identifiant invalide. Utilisez un email (xxx@xxx.xxx) ou un numéro sénégalais (+221xxxxxxxxx)");
      }

      String message = serviceAuthentification.initialiserAuthentification(requete);
      return ResponseEntity.ok(message);
    } catch (Exception e) {
      return ResponseEntity.badRequest().body("Erreur lors du démarrage de l'authentification: " + e.getMessage());
    }
  }

  /**
   * Authentifie un utilisateur avec OTP
   */
  @Operation(summary = "S'authentifier avec OTP", description = "Authentifie un utilisateur en vérifiant son identifiant et le code OTP. Retourne un JWT access token et un refresh token.\n\n**Formats d'identifiant acceptés :**\n- Numéro de téléphone : +221771234567\n- Email : user@example.com")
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
