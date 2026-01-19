package malick.devweb.sett_back.dto.requetes;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import malick.devweb.sett_back.core.langues.francais.ConstantesGeneralesFrancais;
import malick.devweb.sett_back.core.langues.francais.ValidationMessagesFrancais;
import malick.devweb.sett_back.entity.validationChamps.ValidAdresseSenegal;

@Data
@ValidAdresseSenegal
public class RequeteAjoutAdresse {

  @NotBlank(message = ValidationMessagesFrancais.LIBELLE_OBLIGATOIRE)
  @Size(max = ConstantesGeneralesFrancais.LONGUEUR_MAX_LIBELLE, message = ValidationMessagesFrancais.LIBELLE_LONGUEUR_MAX)
  private String libelle;

  @NotNull(message = ValidationMessagesFrancais.LATITUDE_OBLIGATOIRE)
  @DecimalMin(value = "-90.0", message = "La latitude doit être supérieure ou égale à -90")
  @DecimalMax(value = "90.0", message = "La latitude doit être inférieure ou égale à 90")
  private Double latitude;

  @NotNull(message = ValidationMessagesFrancais.LONGITUDE_OBLIGATOIRE)
  @DecimalMin(value = "-180.0", message = "La longitude doit être supérieure ou égale à -180")
  @DecimalMax(value = "180.0", message = "La longitude doit être inférieure ou égale à 180")
  private Double longitude;

  @NotBlank(message = ValidationMessagesFrancais.DETAILS_OBLIGATOIRES)
  @Size(max = ConstantesGeneralesFrancais.LONGUEUR_MAX_DETAILS, message = ValidationMessagesFrancais.DETAILS_LONGUEUR_MAX)
  private String details;

  @Size(max = ConstantesGeneralesFrancais.LONGUEUR_MAX_VILLE, message = ValidationMessagesFrancais.VILLE_LONGUEUR_MAX)
  private String ville;

  @Size(max = ConstantesGeneralesFrancais.LONGUEUR_MAX_QUARTIER, message = ValidationMessagesFrancais.QUARTIER_LONGUEUR_MAX)
  private String quartier;

  @Size(max = ConstantesGeneralesFrancais.LONGUEUR_MAX_RUE, message = ValidationMessagesFrancais.RUE_LONGUEUR_MAX)
  private String rue;

  private Boolean estPrincipale = ConstantesGeneralesFrancais.EST_PRINCIPALE_DEFAUT;

  @Size(max = ConstantesGeneralesFrancais.LONGUEUR_MAX_INSTRUCTIONS, message = ValidationMessagesFrancais.INSTRUCTIONS_LONGUEUR_MAX)
  private String instructionsSupplementaires;
}
