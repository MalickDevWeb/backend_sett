package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

import malick.devweb.sett_back.entity.enums.*;

@Entity
@Table(name = "notifications")
@Getter
@Setter // AJOUTEZ SETTER
@NoArgsConstructor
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
  @Column(name = "type_notification", nullable = false, length = 50)
  private TypeNotification type;

  @Column(name = "destinataire_id", length = 100)
  private String destinataireId; // Email, téléphone ou UUID utilisateur

  @Column(name = "destinataire_type", length = 20)
  private String destinataireType; // Pour filtrage: CLIENT, AGENT, etc.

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
    if (this.statut == null) {
      this.statut = StatutNotification.EN_ATTENTE;
    }
    if (this.priorite == null) {
      this.priorite = PrioriteNotification.NORMALE;
    }
    if (this.tentativesEnvoi == null) {
      this.tentativesEnvoi = 0;
    }
  }

  // =========================
  // CONSTRUCTEUR MÉTIER
  // =========================
  public Notification(
      TypeNotification type,
      String destinataireId,
      String destinataireType,
      String sujet,
      String contenu) {
    this.type = type;
    this.destinataireId = destinataireId;
    this.destinataireType = destinataireType;
    this.sujet = sujet;
    this.contenu = contenu;
    this.statut = StatutNotification.EN_ATTENTE;
    this.priorite = PrioriteNotification.NORMALE;
    this.tentativesEnvoi = 0;
  }

  public Notification(
      TypeNotification type,
      String destinataireId,
      String sujet,
      String contenu) {
    this.type = type;
    this.destinataireId = destinataireId;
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

  public boolean estValidePourEnvoi() {
    return statut == StatutNotification.EN_ATTENTE
        && destinataireId != null
        && !destinataireId.trim().isEmpty()
        && contenu != null
        && !contenu.trim().isEmpty();
  }

  public void definirDestinataireClient(Client client) {
    this.client = client;
    this.destinataireId = client.getEmail() != null ? client.getEmail() : client.getNumeroTelephone();
    this.destinataireType = "CLIENT";
  }

  public void definirDestinataireAgent(Agent agent) {
    this.agent = agent;
    this.destinataireId = agent.getEmail() != null ? agent.getEmail() : agent.getNumeroTelephone();
    this.destinataireType = "AGENT";
  }
}
