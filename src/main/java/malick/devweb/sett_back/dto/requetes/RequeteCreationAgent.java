package malick.devweb.sett_back.dto.requetes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "Demande de Création d'Agent", description = "DTO pour créer un nouvel agent")
public class RequeteCreationAgent {

    @NotBlank
    @Schema(description = "Nom complet de l'agent", example = "Mamadou Diallo")
    private String nomComplet;

    @NotBlank
    @Pattern(regexp = "^[0-9]{9,15}$", message = "Format de numéro de téléphone invalide")
    @Schema(description = "Numéro de téléphone sénégalais", example = "221771234567")
    private String numeroTelephone;

    @NotBlank
    @Schema(description = "Adresse email", example = "mamadou.diallo@sett.sn")
    private String email;

    @Schema(description = "Spécialités de l'agent", example = "Plomberie, Électricité")
    private String specialites;

    @Schema(description = "Zone d'intervention", example = "Dakar, Plateau")
    private String zoneIntervention;

    @Schema(description = "Type de véhicule", example = "Voiture")
    private String vehicule;

    @Schema(description = "Modèle du véhicule", example = "Toyota Corolla")
    private String modeleVehicule;

    @Schema(description = "Immatriculation du véhicule", example = "DK-1234-AB")
    private String immatriculationVehicule;

    @Schema(description = "Salaire de base", example = "150000.00")
    private BigDecimal salaireBase;

    @Schema(description = "Pourcentage de commission", example = "15.0")
    private BigDecimal commissionPourcentage = BigDecimal.valueOf(15.0);

    @Schema(description = "Disponibilités", example = "Lundi au Vendredi, 8h-18h")
    private String disponibilites;
}
