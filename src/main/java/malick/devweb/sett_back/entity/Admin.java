package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import malick.devweb.sett_back.core.abstractClasse.UtilisateurAbstrait;

import java.time.LocalDateTime;

@Entity
@Table(name = "admins")
@DiscriminatorValue("ADMIN")
@Data
@EqualsAndHashCode(callSuper = true)
public class Admin extends UtilisateurAbstrait {

  // ============================
  // Authentification
  // ============================
  @Column(name = "mot_de_passe", nullable = false, length = 255)
  private String motDePasse;

  // ============================
  // Infos techniques
  // ============================
  @Column(name = "derniere_ip_connexion", length = 45)
  private String derniereIpConnexion;

  @Column(name = "date_derniere_activite")
  private LocalDateTime dateDerniereActivite;

  @Column(name = "notifications_actives", nullable = false)
  private Boolean notificationsActives = true;

  // ============================
  // Permissions
  // ============================
  @Column(name = "est_super_admin", nullable = false)
  private Boolean estSuperAdmin = false;

  @Column(name = "peut_gerer_agents", nullable = false)
  private Boolean peutGererAgents = true;

  @Column(name = "peut_gerer_clients", nullable = false)
  private Boolean peutGererClients = true;

  @Column(name = "peut_gerer_reservations", nullable = false)
  private Boolean peutGererReservations = true;

  @Column(name = "peut_gerer_paiements", nullable = false)
  private Boolean peutGererPaiements = true;

  @Column(name = "peut_voir_statistiques", nullable = false)
  private Boolean peutVoirStatistiques = true;

  @Column(name = "peut_configurer_systeme", nullable = false)
  private Boolean peutConfigurerSysteme = false;

  // ============================
  // Constructeurs
  // ============================
  public Admin() {
    super();
  }

  public Admin(String nomComplet, String email, String motDePasse) {
    super();
    this.setNomComplet(nomComplet);
    this.setEmail(email);
    this.motDePasse = motDePasse;
    // Permissions par défaut
    this.estSuperAdmin = false;
  }

  // ============================
  // Méthode abstraite héritée
  // ============================
  @Override
  public String getTypeUtilisateur() {
    return "ADMIN";
  }

  // ============================
  // Méthodes métier
  // ============================

  /**
   * Transforme cet admin en super admin
   */
  public void promouvoirSuperAdmin() {
    this.estSuperAdmin = true;
    this.peutConfigurerSysteme = true;
    this.peutGererAgents = true;
    this.peutGererClients = true;
    this.peutGererReservations = true;
    this.peutGererPaiements = true;
    this.peutVoirStatistiques = true;
  }

  /**
   * Vérifie si l'admin a la permission demandée
   */
  public boolean aPermission(String permission) {
    if (Boolean.TRUE.equals(estSuperAdmin)) {
      return true;
    }

    return switch (permission) {
      case "GERER_AGENTS" -> Boolean.TRUE.equals(peutGererAgents);
      case "GERER_CLIENTS" -> Boolean.TRUE.equals(peutGererClients);
      case "GERER_RESERVATIONS" -> Boolean.TRUE.equals(peutGererReservations);
      case "GERER_PAIEMENTS" -> Boolean.TRUE.equals(peutGererPaiements);
      case "VOIR_STATISTIQUES" -> Boolean.TRUE.equals(peutVoirStatistiques);
      case "CONFIGURER_SYSTEME" -> Boolean.TRUE.equals(peutConfigurerSysteme);
      default -> false;
    };
  }

  /**
   * Met à jour la date de dernière activité
   */
  public void mettreAJourActivite() {
    this.dateDerniereActivite = LocalDateTime.now();
  }
}
