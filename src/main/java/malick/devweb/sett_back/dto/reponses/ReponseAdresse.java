package malick.devweb.sett_back.dto.reponses;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import malick.devweb.sett_back.entity.Adresse;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "Adresse", description = "Informations d'une adresse")
public class ReponseAdresse {

    @Schema(description = "ID unique de l'adresse", example = "1")
    private Long id;

    @Schema(description = "Libellé de l'adresse", example = "Maison")
    private String libelle;

    @Schema(description = "Latitude", example = "14.6937")
    private Double latitude;

    @Schema(description = "Longitude", example = "-17.4441")
    private Double longitude;

    @Schema(description = "Détails de l'adresse", example = "Près du marché Kermel")
    private String details;

    @Schema(description = "Ville", example = "Dakar")
    private String ville;

    @Schema(description = "Quartier", example = "Plateau")
    private String quartier;

    @Schema(description = "Rue", example = "Rue 10")
    private String rue;

    @Schema(description = "Adresse principale", example = "true")
    private Boolean estPrincipale;

    @Schema(description = "Instructions supplémentaires", example = "Sonner à l'interphone")
    private String instructionsSupplementaires;

    @Schema(description = "Date de création", example = "2026-01-16T10:30:00")
    private LocalDateTime dateCreation;

    @Schema(description = "Date de modification", example = "2026-01-16T10:30:00")
    private LocalDateTime dateModification;

    // Mapper depuis l'entité
    public static ReponseAdresse fromEntity(Adresse adresse) {
        ReponseAdresse response = new ReponseAdresse();
        response.setId(adresse.getId());
        response.setLibelle(adresse.getLibelle());
        response.setLatitude(adresse.getLatitude());
        response.setLongitude(adresse.getLongitude());
        response.setDetails(adresse.getDetails());
        response.setVille(adresse.getVille());
        response.setQuartier(adresse.getQuartier());
        response.setRue(adresse.getRue());
        response.setEstPrincipale(adresse.getEstPrincipale());
        response.setInstructionsSupplementaires(adresse.getInstructionsSupplementaires());
        response.setDateCreation(adresse.getDateCreation());
        response.setDateModification(adresse.getDateModification());
        return response;
    }
}
