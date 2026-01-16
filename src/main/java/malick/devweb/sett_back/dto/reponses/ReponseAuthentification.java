package malick.devweb.sett_back.dto.reponses;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "Réponse d'Authentification", description = "Contient les tokens JWT et les informations de l'utilisateur authentifié")
public class ReponseAuthentification {

  @Schema(description = "Token JWT d'accès (Bearer token) valide pendant 24 heures", example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0ZXN0QGV4YW1wbGUuY29tIiwiaWF0IjoxNzY4NTQwNjI5LCJleHAiOjE3Njg2MjcwMjl9.rZA1A3Cw6kZ3sH66JHcaHtAHF51l4BsI8vkglc9BK6s", required = true)
  private String token;

  @Schema(description = "Token de rafraîchissement (refresh token) valide pendant 7 jours, utilisé pour renouveler le token d'accès", example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0ZXN0QGV4YW1wbGUuY29tIiwiaWF0IjoxNzY4NTQwNjI5LCJleHAiOjE3NjkxNDU0Mjl9.nPZBSTazeRXWAXhux7M7SgdKlfvW-8xoHpxpqpdOTjI", required = true)
  private String refreshToken;

  @Schema(description = "Type de token (toujours 'Bearer')", example = "Bearer", defaultValue = "Bearer", required = true)
  private String type = "Bearer";

  @Schema(description = "Email de l'utilisateur authentifié", example = "test@example.com", required = true)
  private String email;

  @Schema(description = "Nom complet de l'utilisateur", example = "Test User", required = true)
  private String nomComplet;

  @Schema(description = "Type d'utilisateur (CLIENT, AGENT, ADMIN)", example = "CLIENT", required = true)
  private String typeUtilisateur;

  @Schema(description = "Liste des rôles assignés à l'utilisateur", example = "[\"ROLE_CLIENT\"]", required = true)
  private List<String> roles;

  public ReponseAuthentification(String token, String refreshToken, String email,
      String nomComplet, String typeUtilisateur, List<String> roles) {
    this.token = token;
    this.refreshToken = refreshToken;
    this.email = email;
    this.nomComplet = nomComplet;
    this.typeUtilisateur = typeUtilisateur;
    this.roles = roles;
    this.type = "Bearer";
  }
}
