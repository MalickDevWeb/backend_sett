package malick.devweb.sett_back.dto.requetes;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequetePaiement {

  @NotNull(message = "L'ID de réservation est obligatoire")
  private UUID reservationId;

  @NotBlank(message = "La méthode de paiement est obligatoire")
  private String methodePaiement;

  @NotNull(message = "Le montant est obligatoire")
  @DecimalMin(value = "100.0", message = "Le montant minimum est de 100 FCFA")
  @DecimalMax(value = "1000000.0", message = "Le montant maximum est de 1 000 000 FCFA")
  private BigDecimal montant;

  @Pattern(regexp = "^\\+221[76-8][0-9]{7}$", message = "Le numéro de téléphone doit être au format +221XXXXXXXXX")
  private String numeroTelephone;

  private String description;

  // Pour les remboursements
  private BigDecimal montantRemboursement;
  private String raison;
  private String methodeRemboursement;

  // Pour les webhooks externes
  private String referenceExterne;
  private String status;
  private BigDecimal montantRecu;
  private String timestamp;
}
