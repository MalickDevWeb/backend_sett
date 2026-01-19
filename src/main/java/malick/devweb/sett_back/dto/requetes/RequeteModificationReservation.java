package malick.devweb.sett_back.dto.requetes;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "Demande de Modification de Réservation", description = "DTO pour modifier une réservation existante")
public class RequeteModificationReservation {

    @Schema(description = "Nouvelle date et heure planifiées pour le service", example = "2026-01-20T15:30:00")
    private LocalDateTime datePlanifiee;

    @Schema(description = "Nouvelle adresse de livraison du service")
    private RequeteCreationReservation.AdresseReservationRequest adresse;

    @Schema(description = "Nouvelle liste des IDs des options sélectionnées", example = "[1, 2, 3]")
    private List<Long> optionsIds;

    @Schema(description = "Nouvelle méthode de paiement", example = "ORANGE_MONEY", allowableValues = {"ORANGE_MONEY", "WAVE", "ESPECES"})
    private String methodePaiement;

    @Schema(description = "Nouvelles notes spéciales du client", example = "Sonner à l'interphone")
    private String notesClient;
}
