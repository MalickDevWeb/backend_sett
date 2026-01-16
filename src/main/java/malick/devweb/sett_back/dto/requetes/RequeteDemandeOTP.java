package malick.devweb.sett_back.dto.requetes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(title = "Requête de Demande OTP", description = "Contient l'identifiant (email ou numéro de téléphone) pour demander un code OTP")
public class RequeteDemandeOTP {

  @NotBlank(message = "L'identifiant est obligatoire (email ou numéro de téléphone)")
  @Schema(description = "Email ou numéro de téléphone de l'utilisateur", example = "test@example.com", required = true)
  private String identifiant;
}
