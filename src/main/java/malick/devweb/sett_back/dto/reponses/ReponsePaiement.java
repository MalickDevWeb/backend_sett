package malick.devweb.sett_back.dto.reponses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReponsePaiement {

  private UUID id;
  private String referencePaiement;
  private UUID reservationId;
  private UUID clientId;
  private String nomClient;
  private UUID agentId;
  private String nomAgent;
  private BigDecimal montant;
  private String methodePaiement;
  private String statut;
  private String referenceTransaction;
  private String detailsTransaction;
  private LocalDateTime dateCreation;
  private LocalDateTime dateTraitement;
  private LocalDateTime dateConfirmation;
  private Boolean estRemboursable;
  private BigDecimal tauxCommission;
  private BigDecimal montantCommission;
  private LocalDateTime dateCommissionPayee;
  private Boolean estCommissionPayee;
  private BigDecimal fraisService;
  private BigDecimal montantNet;
  private String metadata;

  // Constructeur pour réponse simplifiée
  public ReponsePaiement(UUID id, String referencePaiement, UUID reservationId,
      BigDecimal montant, String methodePaiement, String statut,
      LocalDateTime dateCreation, LocalDateTime dateConfirmation) {
    this.id = id;
    this.referencePaiement = referencePaiement;
    this.reservationId = reservationId;
    this.montant = montant;
    this.methodePaiement = methodePaiement;
    this.statut = statut;
    this.dateCreation = dateCreation;
    this.dateConfirmation = dateConfirmation;
  }
}
