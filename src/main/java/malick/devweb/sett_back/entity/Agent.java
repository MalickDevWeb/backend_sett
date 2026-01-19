package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import malick.devweb.sett_back.core.abstractClasse.UtilisateurAbstrait;
import malick.devweb.sett_back.core.enums.StatutAgent;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "agents")
@DiscriminatorValue("AGENT")
@Data
@EqualsAndHashCode(callSuper = true)
public class Agent extends UtilisateurAbstrait {

  // ============================
  // Infos professionnelles
  // ============================
  @Column(name = "specialites", length = 500)
  private String specialites;

  @Column(name = "matricule", unique = true, length = 20)
  private String matricule;

  @Column(name = "zone_intervention", length = 500)
  private String zoneIntervention;

  @Enumerated(EnumType.STRING)
  @Column(name = "statut", nullable = false)
  private StatutAgent statut = StatutAgent.ACTIF;

  // ============================
  // Infos véhicule
  // ============================
  @Column(name = "vehicule", length = 100)
  private String vehicule;

  @Column(name = "modele_vehicule", length = 100)
  private String modeleVehicule;

  @Column(name = "immatriculation_vehicule", length = 20)
  private String immatriculationVehicule;

  // ============================
  // Infos financières
  // ============================
  @Column(name = "salaire_base", precision = 15, scale = 2)
  private BigDecimal salaireBase;

  @Column(name = "commission_pourcentage", precision = 5, scale = 2, nullable = false)
  private BigDecimal commissionPourcentage = BigDecimal.valueOf(15.0);

  // ============================
  // Statistiques
  // ============================
  @Column(name = "nombre_services_realises", nullable = false)
  private Integer nombreServicesRealises = 0;

  @Column(name = "note_moyenne", precision = 3, scale = 2)
  private BigDecimal noteMoyenne;

  @Column(name = "revenus_totaux", precision = 15, scale = 2, nullable = false)
  private BigDecimal revenusTotaux = BigDecimal.ZERO;

  @Column(name = "nombre_avis", nullable = false)
  private Integer nombreAvis = 0;

  @Column(name = "nombre_missions_terminees", nullable = false)
  private Integer nombreMissionsTerminees = 0;

  @Column(name = "taux_success", precision = 5, scale = 2)
  private BigDecimal tauxSuccess;

  @Column(name = "total_commission", precision = 15, scale = 2, nullable = false)
  private BigDecimal totalCommission = BigDecimal.ZERO;

  // ============================
  // Localisation
  // ============================
  @Column(name = "latitude", precision = 10, scale = 8)
  private BigDecimal latitude;

  @Column(name = "longitude", precision = 11, scale = 8)
  private BigDecimal longitude;

  // ============================
  // Formation et documents
  // ============================
  @Column(name = "date_embauche")
  private java.time.LocalDate dateEmbauche;

  @Column(name = "est_forme", nullable = false)
  private Boolean estForme = false;

  @Column(name = "date_derniere_formation")
  private java.time.LocalDate dateDerniereFormation;

  @Column(name = "documents_verifies", length = 1000)
  private String documentsVerifies;

  // ============================
  // Disponibilités
  // ============================
  @Column(name = "disponibilites", length = 1000)
  private String disponibilites;

  // ============================
  // Relations
  // ============================
  @OneToMany(mappedBy = "agent", cascade = CascadeType.ALL)
  private List<Reservation> reservations = new ArrayList<>();

  @OneToMany(mappedBy = "agent", cascade = CascadeType.ALL)
  private List<Paiement> paiements = new ArrayList<>();

  // ============================
  // Constructeurs
  // ============================
  public Agent() {
    super();
  }

  public Agent(String matricule, String nomComplet, String numeroTelephone) {
    super();
    this.matricule = matricule;
    this.setNomComplet(nomComplet);
    this.setNumeroTelephone(numeroTelephone);
  }

  // ============================
  // Méthode abstraite héritée
  // ============================
  @Override
  public String getTypeUtilisateur() {
    return "AGENT";
  }

  // ============================
  // Méthodes métier
  // ============================

  /** Ajoute une réservation à l'agent et incrémente le compteur */
  public void ajouterReservation(Reservation reservation) {
    if (reservation != null) {
      reservations.add(reservation);
      reservation.setAgent(this);
      this.nombreServicesRealises++;
    }
  }

  /** Ajoute des revenus à l'agent */
  public void ajouterRevenus(BigDecimal montant) {
    if (montant != null) {
      this.revenusTotaux = this.revenusTotaux.add(montant);
    }
  }

  /** Met à jour la note moyenne */
  public void mettreAJourNoteMoyenne(BigDecimal nouvelleNote) {
    if (nouvelleNote != null) {
      if (this.noteMoyenne == null) {
        this.noteMoyenne = nouvelleNote;
      } else {
        // Calcul de la moyenne pondérée
        BigDecimal totalNotes = this.noteMoyenne.multiply(BigDecimal.valueOf(this.nombreServicesRealises));
        totalNotes = totalNotes.add(nouvelleNote);
        this.noteMoyenne = totalNotes.divide(BigDecimal.valueOf(this.nombreServicesRealises + 1), 2,
            BigDecimal.ROUND_HALF_UP);
      }
    }
  }

  /** Vérifie si l'agent est disponible */
  public boolean estDisponible() {
    return this.statut == StatutAgent.ACTIF;
  }

  /** Active l'agent */
  public void activer() {
    this.statut = StatutAgent.ACTIF;
  }

  /** Suspend l'agent */
  public void suspendre() {
    this.statut = StatutAgent.SUSPENDU;
  }

  /** Met l'agent en congé */
  public void mettreEnConge() {
    this.statut = StatutAgent.EN_CONGE;
  }

  /** Met à jour la localisation de l'agent */
  public void mettreAJourLocalisation(BigDecimal latitude, BigDecimal longitude) {
    this.latitude = latitude;
    this.longitude = longitude;
  }
}
