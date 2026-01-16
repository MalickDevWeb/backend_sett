package malick.devweb.sett_back.entity;

import java.math.BigDecimal;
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
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import lombok.Data;
import lombok.EqualsAndHashCode;
import malick.devweb.sett_back.core.abstractClasse.UtilisateurAbstrait;

@Entity
@Table(name = "agents")
@DiscriminatorValue("AGENT")
@Data
@EqualsAndHashCode(callSuper = true)
public class Agent extends UtilisateurAbstrait {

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
  private BigDecimal noteMoyenne = BigDecimal.ZERO;

  @Column(name = "nombre_avis")
  private Integer nombreAvis = 0;

  @Column(name = "nombre_missions_terminees")
  private Integer nombreMissionsTerminees = 0;

  @Column(name = "taux_success", precision = 5, scale = 2)
  private BigDecimal tauxSuccess = BigDecimal.ZERO;

  @Column(name = "commission_pourcentage", precision = 5, scale = 2)
  private BigDecimal commissionPourcentage = BigDecimal.valueOf(15.0);

  @Column(name = "salaire_base", precision = 19, scale = 2)
  private BigDecimal salaireBase;

  @Column(name = "total_commission", precision = 19, scale = 2)
  private BigDecimal totalCommission = BigDecimal.ZERO;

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
    this.setNomComplet(nomComplet);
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
  public void mettreAJourLocalisation(BigDecimal latitude, BigDecimal longitude) {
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

  public void ajouterAvis(BigDecimal note) {
    if (note == null || note.compareTo(BigDecimal.ZERO) < 0 || note.compareTo(BigDecimal.valueOf(5)) > 0)
      throw new IllegalArgumentException("Note entre 0 et 5");
    this.noteMoyenne = (this.noteMoyenne.multiply(BigDecimal.valueOf(nombreAvis)).add(note))
        .divide(BigDecimal.valueOf(nombreAvis + 1), 2, BigDecimal.ROUND_HALF_UP);
    this.nombreAvis++;
  }

  public void ajouterCommission(BigDecimal montant) {
    if (montant != null && montant.compareTo(BigDecimal.ZERO) > 0) {
      if (this.totalCommission == null)
        this.totalCommission = BigDecimal.ZERO;
      this.totalCommission = this.totalCommission.add(montant);
    }
  }

  public boolean estDisponible() {
    return "DISPONIBLE".equals(statut) && Boolean.TRUE.equals(getActif()) && estForme;
  }

  public void former() {
    this.estForme = true;
    this.dateDerniereFormation = LocalDate.now();
  }

  public BigDecimal calculerCommission(BigDecimal montantMission) {
    if (commissionPourcentage == null || commissionPourcentage.compareTo(BigDecimal.ZERO) <= 0)
      return BigDecimal.ZERO;
    return montantMission.multiply(commissionPourcentage).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
  }
}

@Embeddable
@Data
class Localisation {
  private BigDecimal latitude;
  private BigDecimal longitude;
  private BigDecimal precisionLocalisation;
  private LocalDateTime dateMiseAJour = LocalDateTime.now();

  public Localisation() {
  }

  public Localisation(BigDecimal latitude, BigDecimal longitude) {
    this.latitude = latitude;
    this.longitude = longitude;
    this.dateMiseAJour = LocalDateTime.now();
  }
}
