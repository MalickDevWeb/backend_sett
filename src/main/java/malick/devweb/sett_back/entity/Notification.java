package malick.devweb.sett_back.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

import malick.devweb.sett_back.core.enums.TypeNotification;
import malick.devweb.sett_back.entity.enums.*;

@Entity
@Table(name = "notifications")
@Getter
@NoArgsConstructor // OBLIGATOIRE pour JPA
@AllArgsConstructor
public class Notification {

  // =========================
  // IDENTIFIANT
  // =========================
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // =========================
  // TYPE & CIBLE
  // =========================
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 50)
  private TypeNotification type;

  @Column(nullable = false, length = 255)
  private String destinataire;

  @Column(length = 200)
  private String sujet;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String contenu;

  // =========================
  // STATUT & PRIORITÉ
  // =========================
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private StatutNotification statut = StatutNotification.EN_ATTENTE;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private PrioriteNotification priorite = PrioriteNotification.NORMALE;

  // =========================
  // DATES
  // =========================
  @Column(name = "date_creation", nullable = false, updatable = false)
  private LocalDateTime dateCreation;

  @Column(name = "date_envoi")
  private LocalDateTime dateEnvoi;

  @Column(name = "date_lecture")
  private LocalDateTime dateLecture;

  // =========================
  // ENVOI
  // =========================
  @Column(name = "tentatives_envoi", nullable = false)
  private Integer tentativesEnvoi = 0;

  @Column(name = "erreur_envoi", length = 500)
  private String erreurEnvoi;

  @Column(name = "reference_externe", length = 100)
  private String referenceExterne;

  @Column(columnDefinition = "TEXT")
  private String metadata;

  // =========================
  // RELATIONS
  // =========================
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "reservation_id")
  private Reservation reservation;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "client_id")
  private Client client;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "agent_id")
  private Agent agent;

  // =========================
  // CALLBACK JPA
  // =========================
  @PrePersist
  protected void onCreate() {
    this.dateCreation = LocalDateTime.now();
    this.statut = StatutNotification.EN_ATTENTE;
    this.priorite = PrioriteNotification.NORMALE;
    this.tentativesEnvoi = 0;
  }

  // =========================
  // CONSTRUCTEUR MÉTIER
  // =========================
  public Notification(
      TypeNotification type,
      String destinataire,
      String sujet,
      String contenu) {
    this.type = type;
    this.destinataire = destinataire;
    this.sujet = sujet;
    this.contenu = contenu;
    this.statut = StatutNotification.EN_ATTENTE;
    this.priorite = PrioriteNotification.NORMALE;
    this.tentativesEnvoi = 0;
  }

  // =========================
  // MÉTHODES MÉTIER (PRO)
  // =========================
  public void marquerCommeEnvoyee(String referenceExterne) {
    this.statut = StatutNotification.ENVOYEE;
    this.dateEnvoi = LocalDateTime.now();
    this.referenceExterne = referenceExterne;
    this.erreurEnvoi = null;
  }

  public void marquerCommeEchouee(String erreur) {
    this.statut = StatutNotification.ECHOUEE;
    this.erreurEnvoi = erreur;
    this.tentativesEnvoi++;
  }

  public void marquerCommeLue() {
    this.statut = StatutNotification.LUE;
    this.dateLecture = LocalDateTime.now();
  }

  public boolean peutEtreReenvoyee() {
    return statut == StatutNotification.ECHOUEE && tentativesEnvoi < 3;
  }

  public void reinitialiserPourNouvelEnvoi() {
    if (peutEtreReenvoyee()) {
      this.statut = StatutNotification.EN_ATTENTE;
    }
  }
}
