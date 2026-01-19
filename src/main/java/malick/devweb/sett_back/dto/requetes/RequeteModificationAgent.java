package malick.devweb.sett_back.dto.requetes;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "Demande de Modification d'Agent", description = "DTO pour modifier un agent existant")
public class RequeteModificationAgent {

    @Schema(description = "Nouveau nom complet", example = "Mamadou Diallo Modifié")
    private String nomComplet;

    @Schema(description = "Nouvelle adresse email", example = "mamadou.diallo.modifie@sett.sn")
    private String email;

    @Schema(description = "Nouvelles spécialités", example = "Plomberie, Électricité, Climatisation")
    private String specialites;

    @Schema(description = "Nouvelle zone d'intervention", example = "Dakar, Plateau, Yoff")
    private String zoneIntervention;

    @Schema(description = "Nouveau type de véhicule", example = "Camionnette")
    private String vehicule;

    @Schema(description = "Nouveau modèle du véhicule", example = "Ford Transit")
    private String modeleVehicule;

    @Schema(description = "Nouvelle immatriculation", example = "DK-5678-CD")
    private String immatriculationVehicule;

    @Schema(description = "Nouveau salaire de base", example = "180000.00")
    private BigDecimal salaireBase;

    @Schema(description = "Nouveau pourcentage de commission", example = "18.0")
    private BigDecimal commissionPourcentage;

    @Schema(description = "Nouvelles disponibilités", example = "Lundi au Samedi, 7h-19h")
    private String disponibilites;
}
