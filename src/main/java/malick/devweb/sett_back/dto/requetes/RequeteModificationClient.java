package malick.devweb.sett_back.dto.requetes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "Demande de Modification Client", description = "Champs modifiables pour un client")
public class RequeteModificationClient {

  @NotBlank(message = "Le nom complet est obligatoire")
  @Size(min = 3, max = 100, message = "Le nom complet doit avoir entre 3 et 100 caractères")
  @Schema(description = "Nom complet du client", example = "Jean Dupont")
  private String nomComplet;

  @NotBlank(message = "L'email est obligatoire")
  @Email(message = "Format d'email invalide")
  @Size(max = 100)
  @Schema(description = "Adresse email du client", example = "jean.dupont@example.com")
  private String email;

  @Pattern(regexp = "^[0-9]{9,15}$", message = "Format de numéro invalide")
  @Schema(description = "Numéro de téléphone sénégalais avec indicatif", example = "+221771234567")
  private String numeroTelephone;

  @Schema(description = "Langue préférée", example = "fr", defaultValue = "fr")
  private String languePreferee;

  @Schema(description = "Accepter les notifications", example = "true")
  private Boolean preferenceNotifications;

  @Schema(description = "Préférences de contact (JSON)", example = "{\"sms\": true, \"email\": true}")
  private String preferencesContact;
}
