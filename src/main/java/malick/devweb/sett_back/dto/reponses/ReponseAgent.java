package malick.devweb.sett_back.dto.reponses;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "Réponse Agent", description = "DTO de réponse pour les informations d'un agent")
public class ReponseAgent {

    @Schema(description = "ID de l'agent", example = "1")
    private Long id;

    @Schema(description = "Nom complet de l'agent", example = "Mamadou Diallo")
    private String nomComplet;

    @Schema(description = "Numéro de téléphone", example = "221771234567")
    private String numeroTelephone;

    @Schema(description = "Adresse email", example = "mamadou.diallo@sett.sn")
    private String email;

    @Schema(description = "Spécialités", example = "Plomberie, Électricité")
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
    private BigDecimal commissionPourcentage;

    @Schema(description = "Disponibilités", example = "Lundi au Vendredi, 8h-18h")
    private String disponibilites;

    @Schema(description = "Statut de l'agent", example = "ACTIF")
    private String statut;

    @Schema(description = "Date de création", example = "2024-01-15T10:30:00")
    private LocalDateTime dateCreation;

    @Schema(description = "Dernière modification", example = "2024-01-16T14:20:00")
    private LocalDateTime dateModification;
}
