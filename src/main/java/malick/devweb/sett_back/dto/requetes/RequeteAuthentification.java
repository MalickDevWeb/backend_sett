package malick.devweb.sett_back.dto.requetes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(title = "Requête d'Authentification", description = "Contient l'identifiant et le code OTP pour l'authentification")
public class RequeteAuthentification {

  @NotBlank(message = "L'identifiant est obligatoire (email ou numéro de téléphone)")
  @Schema(description = "Email ou numéro de téléphone de l'utilisateur", example = "test@example.com", required = true)
  private String identifiant;

  @NotBlank(message = "Le code OTP est obligatoire")
  @Schema(description = "Code OTP à 6 chiffres reçu par SMS/Email", example = "123456", required = true, pattern = "\\d{6}")
  private String codeOtp;
}
