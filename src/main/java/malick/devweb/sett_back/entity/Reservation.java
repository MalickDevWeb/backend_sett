package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import malick.devweb.sett_back.entity.enums.StatusPaiementEnum;
import malick.devweb.sett_back.entity.enums.StatusServiceEnum;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "reservations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

  @Id
  @GeneratedValue
  @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
  private UUID id;

  @Column(name = "numero_reservation", unique = true, length = 20)
  private String numeroReservation;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "client_id", nullable = false)
  private Client client;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "service_id", nullable = false)
  private Service service;

  @ElementCollection
  @CollectionTable(name = "options_reservation", joinColumns = @JoinColumn(name = "reservation_id"))
  @Column(name = "option_id")
  private List<Long> options = new ArrayList<>();

  @Embedded
  private AdresseReservation adresse;

  @Column(name = "date_planifiee", nullable = false)
  private LocalDateTime datePlanifiee;

  @Column(name = "date_debut_reelle")
  private LocalDateTime dateDebutReelle;

  @Column(name = "date_fin_reelle")
  private LocalDateTime dateFinReelle;

  @Enumerated(EnumType.STRING)
  @Column(name = "statut", nullable = false, length = 20)
  private StatusServiceEnum statut;

  @Column(name = "prix_total", nullable = false)
  private Double prixTotal;

  @Enumerated(EnumType.STRING)
  @Column(name = "statut_paiement", nullable = false, length = 20)
  private StatusPaiementEnum statutPaiement = StatusPaiementEnum.EN_ATTENTE;

  @Column(name = "methode_paiement", length = 20)
  private String methodePaiement;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "agent_id")
  private Agent agent;

  @Column(name = "notes_client", length = 1000)
  private String notesClient;

  @Column(name = "notes_internes", length = 1000)
  private String notesInternes;

  @Column(name = "note_service")
  private Integer noteService; // 1-5

  @Column(name = "commentaire_service", length = 1000)
  private String commentaireService;

  @Column(name = "raison_annulation", length = 500)
  private String raisonAnnulation;

  @Column(name = "date_creation", nullable = false, updatable = false)
  private LocalDateTime dateCreation;

  @Column(name = "date_modification")
  private LocalDateTime dateModification;

  @Column(name = "date_modification_statut")
  private LocalDateTime dateModificationStatut;

  @OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private Paiement paiement;

  @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL)
  private List<Notification> notifications = new ArrayList<>();

  // ============================
  // Hooks JPA
  // ============================
  @PrePersist
  protected void onCreate() {
    dateCreation = LocalDateTime.now();
    dateModification = LocalDateTime.now();
    dateModificationStatut = LocalDateTime.now();
    if (numeroReservation == null) {
      numeroReservation = "RES" + System.currentTimeMillis();
    }
    if (statut == null) {
      statut = StatusServiceEnum.EN_ENTENTE;
    }
    if (statutPaiement == null) {
      statutPaiement = StatusPaiementEnum.EN_ATTENTE;
    }
  }

  @PreUpdate
  protected void onUpdate() {
    dateModification = LocalDateTime.now();
  }

  // ============================
  // Constructeur personnalisé
  // ============================
  public Reservation(Client client, Service service, LocalDateTime datePlanifiee, Double prixTotal) {
    this.client = client;
    this.service = service;
    this.datePlanifiee = datePlanifiee;
    this.prixTotal = prixTotal;
    this.statut = StatusServiceEnum.EN_ENTENTE;
    this.statutPaiement = StatusPaiementEnum.EN_ATTENTE;
    this.numeroReservation = "RES" + System.currentTimeMillis();
  }

  // ============================
  // Méthodes métier
  // ============================
  public void confirmer() {
    this.statut = StatusServiceEnum.EN_COURS;
    this.dateModificationStatut = LocalDateTime.now();
  }

  public void annuler(String raison) {
    this.statut = StatusServiceEnum.ANNULEE;
    this.raisonAnnulation = raison;
    this.dateModificationStatut = LocalDateTime.now();
  }

  public void assignerAgent(Agent agent) {
    this.agent = agent;
    this.statut = StatusServiceEnum.ASSIGNEE;
    this.dateModificationStatut = LocalDateTime.now();
  }

  public void demarrerService() {
    this.statut = StatusServiceEnum.EN_COURS;
    this.dateDebutReelle = LocalDateTime.now();
    this.dateModificationStatut = LocalDateTime.now();
  }

  public void terminer() {
    this.statut = StatusServiceEnum.TERMINE;
    this.dateFinReelle = LocalDateTime.now();
    this.dateModificationStatut = LocalDateTime.now();
  }

  public boolean peutEtreAnnulee() {
    return statut == StatusServiceEnum.EN_ENTENTE || statut == StatusServiceEnum.EN_COURS;
  }

  public boolean estEnCours() {
    return statut == StatusServiceEnum.EN_COURS;
  }

  public boolean estTerminee() {
    return statut == StatusServiceEnum.TERMINE;
  }
}

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
class AdresseReservation {

  @Column(name = "latitude_adresse", nullable = false)
  private Double latitude;

  @Column(name = "longitude_adresse", nullable = false)
  private Double longitude;

  @Column(name = "details_adresse", nullable = false, length = 500)
  private String details;

  @Column(name = "ville_adresse", length = 100)
  private String ville;

  @Column(name = "quartier_adresse", length = 100)
  private String quartier;

  @Column(name = "rue_adresse", length = 200)
  private String rue;

  @Column(name = "instructions_adresse", length = 1000)
  private String instructions;
}
