package malick.devweb.sett_back.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import malick.devweb.sett_back.core.abstractClasse.UtilisateurAbstrait;


@Table(name = "agents")
@DiscriminatorValue("AGENT")
@Data
@EqualsAndHashCode(callSuper = true)

public class Agent extends UtilisateurAbstrait{
  @Column(name = "matricule", unique = true, length = 20)
  private String matricule;

  @Column(name = "specialites", length = 500)
  private String specialites;

  @Column(name = "zone_intervention", length = 500)
  private String zoneIntervention;

  @Embedded
  private Localisation localisationActuelle;

  @Column(name = "statut", nullable = false, length = 20)
  private String statut = "DISPONIBLE";

  @Column(name = "vehicule", length = 50)
  private String vehicule;

  @Column(name = "modele_vehicule", length = 50)
  private String modeleVehicule;

  @Column(name = "immatriculation_vehicule", length = 20)
  private String immatriculationVehicule;

  @Column(name = "note_moyenne", precision = 3, scale = 2)
  private Double noteMoyenne = 0.0;

  @Column(name = "nombre_avis")
  private Integer nombreAvis = 0;

  @Column(name = "nombre_missions_terminees")
  private Integer nombreMissionsTerminees = 0;

  @Column(name = "taux_success")
  private Double tauxSuccess = 0.0;

  @Column(name = "commission_pourcentage")
  private Double commissionPourcentage = 15.0;

  @Column(name = "salaire_base")
  private Double salaireBase;

  @Column(name = "total_commission")
  private Double totalCommission = 0.0;

  @Column(name = "date_embauche")
  private LocalDate dateEmbauche;

  @Column(name = "date_derniere_mission")
  private LocalDateTime dateDerniereMission;

  @Column(name = "disponibilites", length = 1000)
  private String disponibilites;

  @Column(name = "est_forme", nullable = false)
  private Boolean estForme = false;

  @Column(name = "date_derniere_formation")
  private LocalDate dateDerniereFormation;

  @Column(name = "documents_verifies", length = 2000)
  private String documentsVerifies;

  @OneToMany(mappedBy = "agent", cascade = CascadeType.ALL)
  private List<Reservation> reservations = new ArrayList<>();

  @OneToMany(mappedBy = "agent", cascade = CascadeType.ALL)
  private List<Paiement> paiementsCommission = new ArrayList<>();

  public Agent() {
    super();
    this.dateEmbauche = LocalDate.now();
  }

  public Agent(String matricule, String nomComplet, String numeroTelephone) {
    super();
    this.matricule = matricule;
    this.setNomComplet(nomComplet); // <-- ici
    this.setNumeroTelephone(numeroTelephone);
    this.dateEmbauche = LocalDate.now();
  }

  @Override
  public String getTypeUtilisateur() {
    return "AGENT";
  }

  // ============================
  // Getters immuables pour les collections
  // ============================
  public List<Reservation> getReservations() {
    return Collections.unmodifiableList(reservations);
  }

  public List<Paiement> getPaiementsCommission() {
    return Collections.unmodifiableList(paiementsCommission);
  }

  // ============================
  // Méthodes métier
  // ============================
  public void mettreAJourLocalisation(Double latitude, Double longitude) {
    if (localisationActuelle == null)
      localisationActuelle = new Localisation();
    localisationActuelle.setLatitude(latitude);
    localisationActuelle.setLongitude(longitude);
    localisationActuelle.setDateMiseAJour(LocalDateTime.now());
  }

  public void changerStatut(String nouveauStatut) {
    if (nouveauStatut != null && !nouveauStatut.isBlank())
      this.statut = nouveauStatut;
  }

  public void ajouterMissionTerminee() {
    this.nombreMissionsTerminees++;
    this.dateDerniereMission = LocalDateTime.now();
  }

  public void ajouterAvis(Double note) {
    if (note == null || note < 0 || note > 5)
      throw new IllegalArgumentException("Note entre 0 et 5");
    this.noteMoyenne = ((this.noteMoyenne * this.nombreAvis) + note) / (this.nombreAvis + 1);
    this.nombreAvis++;
  }

  public void ajouterCommission(Double montant) {
    if (montant != null && montant > 0)
      this.totalCommission += montant;
  }

  public boolean estDisponible() {
    return "DISPONIBLE".equals(statut) && Boolean.TRUE.equals(getActif()) && estForme;
  }

  public void former() {
    this.estForme = true;
    this.dateDerniereFormation = LocalDate.now();
  }

  public Double calculerCommission(Double montantMission) {
    if (commissionPourcentage == null || commissionPourcentage <= 0)
      return 0.0;
    return montantMission * (commissionPourcentage / 100);
  }
}

@Embeddable
@Data
class Localisation {
  private Double latitude;
  private Double longitude;
  private Double precisionLocalisation;
  private LocalDateTime dateMiseAJour = LocalDateTime.now();

  public Localisation() {
  }

  public Localisation(Double latitude, Double longitude) {
    this.latitude = latitude;
    this.longitude = longitude;
    this.dateMiseAJour = LocalDateTime.now();
  }
}
