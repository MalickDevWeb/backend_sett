package malick.devweb.sett_back.dto.requetes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "Demande de Création de Réservation", description = "DTO pour créer une nouvelle réservation de service")
public class RequeteCreationReservation {

  @NotNull
  @Schema(description = "ID du client", example = "123e4567-e89b-12d3-a456-426614174000")
  private String clientId;

  @NotNull
  @Schema(description = "ID du service", example = "1")
  private Long serviceId;

  @NotNull
  @Schema(description = "Date et heure planifiées pour le service", example = "2026-01-20T14:30:00")
  private LocalDateTime datePlanifiee;

  @Schema(description = "Adresse de livraison du service")
  private AdresseReservationRequest adresse;

  @Schema(description = "Liste des IDs des options sélectionnées", example = "[1, 2, 3]")
  private List<Long> optionsIds;

  @Schema(description = "Méthode de paiement", example = "ORANGE_MONEY", allowableValues = { "ORANGE_MONEY", "WAVE",
      "ESPECES" })
  private String methodePaiement;

  @Schema(description = "Notes spéciales du client", example = "Sonner à l'interphone")
  private String notesClient;

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  @Schema(title = "Adresse de Réservation")
  public static class AdresseReservationRequest {

    @NotNull
    @Schema(description = "Latitude de l'adresse", example = "14.6937")
    private Double latitude;

    @NotNull
    @Schema(description = "Longitude de l'adresse", example = "-17.4441")
    private Double longitude;

    @NotNull
    @Schema(description = "Détails de l'adresse", example = "Près du marché Kermel")
    private String details;

    @Schema(description = "Ville", example = "Dakar")
    private String ville;

    @Schema(description = "Quartier", example = "Plateau")
    private String quartier;

    @Schema(description = "Rue", example = "Rue 10")
    private String rue;

    @Schema(description = "Instructions supplémentaires", example = "Sonner à l'interphone")
    private String instructions;
  }
}
