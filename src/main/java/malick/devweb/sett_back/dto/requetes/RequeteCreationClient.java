package malick.devweb.sett_back.dto.requetes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import malick.devweb.sett_back.core.langues.francais.ConstantesGeneralesFrancais;
import malick.devweb.sett_back.core.langues.francais.ValidationMessagesFrancais;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "Demande de Création de Client", description = "Informations requises pour créer un nouveau client")
public class RequeteCreationClient {

   @NotBlank(message = ValidationMessagesFrancais.TELEPHONE_OBLIGATOIRE)
   @Pattern(regexp = ConstantesGeneralesFrancais.PATTERN_TELEPHONE, message = ValidationMessagesFrancais.TELEPHONE_INVALIDE)
   @Schema(description = "Numéro de téléphone sénégalais avec indicatif", example = "+221771234567")
   private String numeroTelephone;

   @NotBlank(message = ValidationMessagesFrancais.NOM_COMPLET_OBLIGATOIRE)
   @Schema(description = "Nom complet du client", example = "Jean Dupont")
   private String nomComplet;

   @NotBlank(message = ValidationMessagesFrancais.EMAIL_OBLIGATOIRE)
   @Email(message = ValidationMessagesFrancais.EMAIL_INVALIDE)
   @Schema(description = "Adresse email du client", example = "jean.dupont@example.com")
   private String email;

   @Schema(description = "Langue préférée", example = "fr", defaultValue = "fr")
   private String languePreferee = ConstantesGeneralesFrancais.LANGUE_DEFAUT;

   @Schema(description = "Accepter les notifications", example = "true", defaultValue = "true")
   private Boolean preferenceNotifications = ConstantesGeneralesFrancais.NOTIFICATIONS_DEFAUT;

}
