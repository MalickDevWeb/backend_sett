package malick.devweb.sett_back.core.abstractClasse;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import malick.devweb.sett_back.entity.RoleUtilisateur;
import malick.devweb.sett_back.entity.validationChamps.telephone.TelephoneSenegal;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "utilisateurs")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "type_utilisateur", discriminatorType = DiscriminatorType.STRING)
@AllArgsConstructor
@NoArgsConstructor
public abstract class UtilisateurAbstrait {

  @Id
  @GeneratedValue
  @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
  private UUID id;

  @NotBlank(message = "Le nom complet est obligatoire")
  @Size(max = 100, message = "Le nom complet ne doit pas dépasser 100 caractères")
  @Column(name = "nom_complet", nullable = false, length = 100)
  private String nomComplet;

  @NotBlank(message = "L'email est obligatoire")
  @Email(message = "Format d'email invalide")
  @Size(max = 100)
  @Column(name = "email", unique = true, length = 100)
  private String email;

  @TelephoneSenegal
  @Column(name = "numero_telephone", nullable = false, unique = true, length = 15)
  private String numeroTelephone;

  @NotNull
  @Column(name = "actif", nullable = false)
  private Boolean actif = true;

  @Column(name = "photo_url", length = 500)
  private String photoUrl;

  @NotNull
  @Column(name = "date_creation", nullable = false, updatable = false)
  private LocalDateTime dateCreation;

  @Column(name = "date_modification")
  private LocalDateTime dateModification;

  @Column(name = "date_derniere_connexion")
  private LocalDateTime dateDerniereConnexion;

  @ManyToMany(fetch = FetchType.EAGER)
  @JoinTable(name = "utilisateur_roles", joinColumns = @JoinColumn(name = "utilisateur_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
  private Set<RoleUtilisateur> roles = new HashSet<>();

  @PrePersist
  protected void onCreate() {
    dateCreation = LocalDateTime.now();
    dateModification = LocalDateTime.now();
    actif = true;
  }

  @PreUpdate
  protected void onUpdate() {
    dateModification = LocalDateTime.now();
  }

  // ============================
  // Getters & Setters
  // ============================

  public UUID getId() {
    return id;
  }

  public String getNomComplet() {
    return nomComplet;
  }

  public void setNomComplet(String nomComplet) {
    this.nomComplet = nomComplet;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getNumeroTelephone() {
    return numeroTelephone;
  }

  public void setNumeroTelephone(String numeroTelephone) {
    this.numeroTelephone = numeroTelephone;
  }

  public Boolean getActif() {
    return actif;
  }

  public void activer() {
    this.actif = true;
  }

  public void desactiver() {
    this.actif = false;
  }

  public String getPhotoUrl() {
    return photoUrl;
  }

  public void setPhotoUrl(String photoUrl) {
    this.photoUrl = photoUrl;
  }

  public LocalDateTime getDateCreation() {
    return dateCreation;
  }

  public LocalDateTime getDateModification() {
    return dateModification;
  }

  public LocalDateTime getDateDerniereConnexion() {
    return dateDerniereConnexion;
  }

  public void setDateDerniereConnexion(LocalDateTime dateDerniereConnexion) {
    this.dateDerniereConnexion = dateDerniereConnexion;
  }

  // ============================
  // Méthodes pour gérer les rôles
  // ============================

  public Set<RoleUtilisateur> getRoles() {
    return Collections.unmodifiableSet(roles); // lecture seule pour l'extérieur
  }

  public void ajouterRole(RoleUtilisateur role) {
    if (role != null) {
      roles.add(role);
    }
  }

  public void retirerRole(RoleUtilisateur role) {
    if (role != null) {
      roles.remove(role);
    }
  }

  // ============================
  // Méthode abstraite pour le type utilisateur
  // ============================
  public abstract String getTypeUtilisateur();
}
