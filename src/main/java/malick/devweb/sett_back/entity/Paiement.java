package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import malick.devweb.sett_back.entity.enums.StatusPaiementEnum;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "paiements")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Paiement {

  @Id
  @GeneratedValue
  @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
  private UUID id;

  @Column(name = "reference_paiement", unique = true, length = 50)
  private String referencePaiement;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "reservation_id", nullable = false, unique = true)
  private Reservation reservation;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "client_id", nullable = false)
  private Client client;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "agent_id")
  private Agent agent;

  @Column(name = "methode_paiement", nullable = false, length = 20)
  private String methodePaiement;

  @Column(name = "montant", nullable = false, precision = 10, scale = 2)
  private BigDecimal montant;

  @Enumerated(EnumType.STRING)
  @Column(name = "statut", nullable = false, length = 20)
  private StatusPaiementEnum statut = StatusPaiementEnum.EN_ATTENTE;

  @Column(name = "reference_transaction", length = 100)
  private String referenceTransaction;

  @Column(name = "details_transaction", length = 1000)
  private String detailsTransaction;

  @Column(name = "date_creation", nullable = false, updatable = false)
  private LocalDateTime dateCreation;

  @Column(name = "date_traitement")
  private LocalDateTime dateTraitement;

  @Column(name = "date_confirmation")
  private LocalDateTime dateConfirmation;

  @Column(name = "est_remboursable")
  private Boolean estRemboursable = true;

  @Column(name = "taux_commission", precision = 5, scale = 2)
  private BigDecimal tauxCommission;

  @Column(name = "montant_commission", precision = 10, scale = 2)
  private BigDecimal montantCommission;

  @Column(name = "date_commission_payee")
  private LocalDateTime dateCommissionPayee;

  @Column(name = "est_commission_payee")
  private Boolean estCommissionPayee = false;

  @Column(name = "frais_service", precision = 10, scale = 2)
  private BigDecimal fraisService;

  @Column(name = "montant_net", precision = 10, scale = 2)
  private BigDecimal montantNet;

  @Column(name = "metadata", length = 2000)
  private String metadata;

  @PrePersist
  protected void onCreate() {
    dateCreation = LocalDateTime.now();
    if (referencePaiement == null) {
      referencePaiement = "PAY" + System.currentTimeMillis();
    }
  }

  public Paiement(Reservation reservation, Client client, String methodePaiement, BigDecimal montant) {
    this.reservation = reservation;
    this.client = client;
    this.methodePaiement = methodePaiement;
    this.montant = montant.setScale(2, RoundingMode.HALF_UP);
    this.statut = StatusPaiementEnum.EN_ATTENTE;
    this.referencePaiement = "PAY" + System.currentTimeMillis();
  }

  // ============================
  // Méthodes métier
  // ============================
  public void traiter(String referenceTransaction, String details) {
    this.referenceTransaction = referenceTransaction;
    this.detailsTransaction = details;
    this.statut = StatusPaiementEnum.REUSSI;
    this.dateTraitement = LocalDateTime.now();
    this.dateConfirmation = LocalDateTime.now();

    if (this.reservation != null) {
      this.reservation.setStatutPaiement(StatusPaiementEnum.REUSSI);
    }
  }

  public void echouer(String raison) {
    this.statut = StatusPaiementEnum.ECHOUE;
    this.dateTraitement = LocalDateTime.now();
    this.detailsTransaction = "Échec: " + raison;

    if (this.reservation != null) {
      this.reservation.setStatutPaiement(StatusPaiementEnum.ECHOUE);
    }
  }

  public void rembourser(String referenceRemboursement) {
    if (!Boolean.TRUE.equals(this.estRemboursable)) {
      throw new IllegalStateException("Ce paiement n'est pas remboursable");
    }
    this.statut = StatusPaiementEnum.REMBOURSE;
    this.referenceTransaction = referenceRemboursement;
    this.dateConfirmation = LocalDateTime.now();

    if (this.reservation != null) {
      this.reservation.setStatutPaiement(StatusPaiementEnum.REMBOURSE);
    }
  }

  public void calculerCommission(BigDecimal taux) {
    if (taux == null || taux.compareTo(BigDecimal.ZERO) <= 0) {
      this.tauxCommission = BigDecimal.ZERO;
      this.montantCommission = BigDecimal.ZERO;
    } else {
      this.tauxCommission = taux.setScale(2, RoundingMode.HALF_UP);
      this.montantCommission = this.montant.multiply(taux).setScale(2, RoundingMode.HALF_UP);
    }

    if (this.fraisService == null) {
      this.fraisService = BigDecimal.ZERO;
    }

    this.montantNet = this.montant.subtract(this.montantCommission).subtract(this.fraisService)
        .setScale(2, RoundingMode.HALF_UP);
  }

  public void payerCommission() {
    if (montantCommission != null && montantCommission.compareTo(BigDecimal.ZERO) > 0) {
      this.estCommissionPayee = true;
      this.dateCommissionPayee = LocalDateTime.now();
      if (this.agent != null) {
        this.agent.ajouterCommission(this.montantCommission);
      }
    }
  }
}
