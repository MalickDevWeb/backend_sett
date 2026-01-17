package malick.devweb.sett_back.dto.requetes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Requête pour initialiser l'authentification (inscription ou connexion)
 * Accepte soit un numéro de téléphone soit un email
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Requête d'initialisation d'authentification")
public class RequeteInitAuthentification {

  @NotBlank(message = "L'identifiant est obligatoire")
  @Schema(description = "Identifiant de connexion : email (format: user@domain.com) OU numéro de téléphone sénégalais (format: +221XXXXXXXXX)",
          example = "+221771234567",
          required = true)
  private String identifiant;

  /**
   * Valide que l'identifiant est soit un email soit un numéro de téléphone
   * sénégalais
   */
  public boolean isEmail() {
    return identifiant != null && identifiant.contains("@");
  }

  public boolean isNumeroTelephone() {
    return identifiant != null && identifiant.matches("^\\+221[0-9]{9}$");
  }

  public boolean isValide() {
    return isEmail() || isNumeroTelephone();
  }
}
