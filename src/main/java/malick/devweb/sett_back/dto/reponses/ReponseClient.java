package malick.devweb.sett_back.dto.reponses;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "Réponse Client", description = "Informations complètes d'un client")
public class ReponseClient {

  @Schema(description = "Identifiant unique du client", example = "1")
  private String id;

  @Schema(description = "Nom complet du client", example = "Jean Dupont")
  private String nomComplet;

  @Schema(description = "Adresse email du client", example = "jean.dupont@example.com")
  private String email;

  @Schema(description = "Numéro de téléphone du client", example = "+221771234567")
  private String numeroTelephone;

  @Schema(description = "URL de la photo de profil", example = "https://example.com/photo.jpg")
  private String photoUrl;

  @Schema(description = "Si le client est vérifié", example = "true")
  private Boolean estVerifie;

  @Schema(description = "Langue préférée", example = "fr")
  private String languePreferee;

  @Schema(description = "Préférence notifications", example = "true")
  private Boolean preferenceNotifications;

  @Schema(description = "Nombre total de réservations", example = "5")
  private Integer nombreReservations;

  @Schema(description = "Montant total dépensé", example = "150000.00")
  private Double montantTotalDepense;

  @Schema(description = "Date d'inscription du client", example = "2025-01-15")
  private LocalDate clientDepuis;

  @Schema(description = "Note moyenne donnée par les agents", example = "4.5")
  private Double noteMoyenne;

  @Schema(description = "Préférences de contact (JSON)", example = "{\"sms\": true, \"email\": true}")
  private String preferencesContact;

  @Schema(description = "Date de création", example = "2025-01-15T10:30:00")
  private LocalDateTime dateCreation;

  @Schema(description = "Date de dernière modification", example = "2025-01-16T14:20:00")
  private LocalDateTime dateModification;

  @Schema(description = "Date de dernière connexion", example = "2025-01-16T09:15:00")
  private LocalDateTime dateDerniereConnexion;

  @Schema(description = "Liste des adresses du client")
  private List<ReponseAdresse> adresses;
}
