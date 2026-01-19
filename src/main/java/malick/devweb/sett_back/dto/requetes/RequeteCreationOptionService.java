package malick.devweb.sett_back.dto.requetes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
@Schema(description = "Requête de création d'une option de service")
public class RequeteCreationOptionService {

  @NotBlank(message = "L'identifiant est obligatoire")
  @Schema(description = "Identifiant unique de l'option", example = "lavage_complet")
  private String identifiant;

  @NotBlank(message = "Le nom est obligatoire")
  @Schema(description = "Nom de l'option", example = "Lavage Complet")
  private String nom;

  @Schema(description = "Description de l'option", example = "Nettoyage complet avec lavage")
  private String description;

  @NotNull(message = "Le prix est obligatoire")
  @Positive(message = "Le prix doit être positif")
  @Schema(description = "Prix de l'option", example = "5000.0")
  private Double prix;

  @Schema(description = "Durée ajoutée en minutes", example = "30")
  private Integer dureeAjoutMinutes;

  @Schema(description = "Ordre d'affichage", example = "1")
  private Integer ordreAffichage;

  @Schema(description = "Icône de l'option", example = "fas fa-soap")
  private String icone;
}
