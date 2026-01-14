package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import malick.devweb.sett_back.core.abstractClasse.UtilisateurAbstrait;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clients")
@DiscriminatorValue("CLIENT")
@Data
@EqualsAndHashCode(callSuper = true)
public class Client extends UtilisateurAbstrait {

  // ============================
  // Infos client
  // ============================
  @Column(name = "est_verifie", nullable = false)
  private Boolean estVerifie = false;

  @Column(name = "preference_notifications", nullable = false)
  private Boolean preferenceNotifications = true;

  @Column(name = "langue_preferee", length = 10)
  private String languePreferee = "fr";

  @Column(name = "nombre_reservations", nullable = false)
  private Integer nombreReservations = 0;

  @Column(name = "montant_total_depense", nullable = false)
  private Double montantTotalDepense = 0.0;

  @Column(name = "client_depuis")
  private LocalDate clientDepuis;

  @Column(name = "note_moyenne")
  private Double noteMoyenne;

  @Column(name = "preferences_contact", length = 1000)
  private String preferencesContact; // JSON ou liste sérialisée

  // ============================
  // Relations
  // ============================
  @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Adresse> adresses = new ArrayList<>();

  @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
  private List<Reservation> reservations = new ArrayList<>();

  @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
  private List<Paiement> paiements = new ArrayList<>();

  // ============================
  // Constructeurs
  // ============================
  public Client() {
    super();
    this.clientDepuis = LocalDate.now();
  }

  public Client(String nomComplet, String email, String numeroTelephone) {
    super();
    this.setNomComplet(nomComplet);
    this.setEmail(email);
    this.setNumeroTelephone(numeroTelephone);
    this.clientDepuis = LocalDate.now();
  }

  // ============================
  // Méthode abstraite héritée
  // ============================
  @Override
  public String getTypeUtilisateur() {
    return "CLIENT";
  }

  // ============================
  // Méthodes métier
  // ============================

  /** Vérifie le compte du client */
  public void verifierCompte() {
    this.estVerifie = true;
  }

  /** Ajoute une adresse au client et définit la relation bidirectionnelle */
  public void ajouterAdresse(Adresse adresse) {
    if (adresse != null) {
      adresses.add(adresse);
      adresse.setClient(this);
    }
  }

  /** Ajoute une réservation et incrémente le compteur */
  public void ajouterReservation(Reservation reservation) {
    if (reservation != null) {
      reservations.add(reservation);
      reservation.setClient(this);
      this.nombreReservations++;
    }
  }

  /** Ajoute un montant aux dépenses totales du client */
  public void ajouterDepense(Double montant) {
    if (montant != null) {
      montantTotalDepense += montant;
    }
  }

  /**
   * Retourne l'adresse principale ou la première adresse si aucune n'est
   * principale
   */
  public Adresse getAdressePrincipale() {
    return adresses.stream()
        .filter(Adresse::getEstPrincipale)
        .findFirst()
        .orElse(adresses.isEmpty() ? null : adresses.get(0));
  }
}
