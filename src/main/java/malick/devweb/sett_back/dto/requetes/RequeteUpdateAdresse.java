package malick.devweb.sett_back.dto.requetes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import malick.devweb.sett_back.core.langues.francais.ConstantesGeneralesFrancais;
import malick.devweb.sett_back.core.langues.francais.ValidationMessagesFrancais;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequeteUpdateAdresse {

    @Schema(description = "Libellé de l'adresse", example = "Maison")
    @Size(max = ConstantesGeneralesFrancais.LONGUEUR_MAX_LIBELLE, message = ValidationMessagesFrancais.LIBELLE_LONGUEUR_MAX)
    private String libelle;

    @Schema(description = "Latitude de l'adresse", example = "14.6937")
    private Double latitude;

    @Schema(description = "Longitude de l'adresse", example = "-17.4441")
    private Double longitude;

    @Schema(description = "Détails de l'adresse", example = "Près du marché Kermel")
    @Size(max = ConstantesGeneralesFrancais.LONGUEUR_MAX_DETAILS, message = ValidationMessagesFrancais.DETAILS_LONGUEUR_MAX)
    private String details;

    @Schema(description = "Ville", example = "Dakar")
    @Size(max = ConstantesGeneralesFrancais.LONGUEUR_MAX_VILLE, message = ValidationMessagesFrancais.VILLE_LONGUEUR_MAX)
    private String ville;

    @Schema(description = "Quartier", example = "Plateau")
    @Size(max = ConstantesGeneralesFrancais.LONGUEUR_MAX_QUARTIER, message = ValidationMessagesFrancais.QUARTIER_LONGUEUR_MAX)
    private String quartier;

    @Schema(description = "Rue", example = "Rue 10")
    @Size(max = ConstantesGeneralesFrancais.LONGUEUR_MAX_RUE, message = ValidationMessagesFrancais.RUE_LONGUEUR_MAX)
    private String rue;

    @Schema(description = "Adresse principale", example = "true")
    private Boolean estPrincipale;

    @Schema(description = "Instructions supplémentaires", example = "Sonner à l'interphone")
    @Size(max = ConstantesGeneralesFrancais.LONGUEUR_MAX_INSTRUCTIONS, message = ValidationMessagesFrancais.INSTRUCTIONS_LONGUEUR_MAX)
    private String instructionsSupplementaires;
}
