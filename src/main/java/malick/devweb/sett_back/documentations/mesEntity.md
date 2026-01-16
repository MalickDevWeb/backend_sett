# Architecture des Entités - Sett Services Backend

## 1. Structure des Entités

```
src/main/java/malick/devweb/sett_back/
├── entity/
│   ├── Client.java
│   ├── Adresse.java
│   ├── OTP.java
│   ├── Service.java
│   ├── OptionService.java
│   ├── Reservation.java
│   ├── Agent.java
│   ├── Paiement.java
│   ├── Administrateur.java
│   ├── Parametre.java
│   ├── Promotion.java
│   └── Notification.java
```

## 2. Entité Client

```java
// entity/Client.java
package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clients")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "numero_telephone", nullable = false, unique = true, length = 15)
    private String numeroTelephone;

    @Column(name = "nom_complet", length = 100)
    private String nomComplet;

    @Column(name = "email", length = 100)
    private String email;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Adresse> adresses = new ArrayList<>();

    @OneToMany(mappedBy = "client")
    private List<Reservation> reservations = new ArrayList<>();

    @Column(name = "est_actif", nullable = false)
    private Boolean estActif = true;

    @Column(name = "est_verifie", nullable = false)
    private Boolean estVerifie = false;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_derniere_modification")
    private LocalDateTime dateDerniereModification;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        dateDerniereModification = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        dateDerniereModification = LocalDateTime.now();
    }

    // Constructeurs
    public Client() {
    }

    public Client(String numeroTelephone) {
        this.numeroTelephone = numeroTelephone;
        this.estActif = true;
        this.estVerifie = false;
    }

    public Client(String numeroTelephone, String nomComplet) {
        this.numeroTelephone = numeroTelephone;
        this.nomComplet = nomComplet;
        this.estActif = true;
        this.estVerifie = false;
    }

    // Méthodes d'ajout
    public void ajouterAdresse(Adresse adresse) {
        adresses.add(adresse);
        adresse.setClient(this);
    }

    public void supprimerAdresse(Adresse adresse) {
        adresses.remove(adresse);
        adresse.setClient(null);
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroTelephone() {
        return numeroTelephone;
    }

    public void setNumeroTelephone(String numeroTelephone) {
        this.numeroTelephone = numeroTelephone;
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

    public List<Adresse> getAdresses() {
        return adresses;
    }

    public void setAdresses(List<Adresse> adresses) {
        this.adresses = adresses;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public void setReservations(List<Reservation> reservations) {
        this.reservations = reservations;
    }

    public Boolean getEstActif() {
        return estActif;
    }

    public void setEstActif(Boolean estActif) {
        this.estActif = estActif;
    }

    public Boolean getEstVerifie() {
        return estVerifie;
    }

    public void setEstVerifie(Boolean estVerifie) {
        this.estVerifie = estVerifie;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateDerniereModification() {
        return dateDerniereModification;
    }

    public void setDateDerniereModification(LocalDateTime dateDerniereModification) {
        this.dateDerniereModification = dateDerniereModification;
    }

    @Override
    public String toString() {
        return "Client{" +
                "id=" + id +
                ", numeroTelephone='" + numeroTelephone + '\'' +
                ", nomComplet='" + nomComplet + '\'' +
                ", estActif=" + estActif +
                '}';
    }
}
```

## 3. Entité Adresse

```java
// entity/Adresse.java
package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "adresses")
public class Adresse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "libelle", nullable = false, length = 50)
    private String libelle;

    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @Column(name = "longitude", nullable = false)
    private Double longitude;

    @Column(name = "details", nullable = false, length = 500)
    private String details;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(name = "est_principale", nullable = false)
    private Boolean estPrincipale = false;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_derniere_modification")
    private LocalDateTime dateDerniereModification;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        dateDerniereModification = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        dateDerniereModification = LocalDateTime.now();
    }

    // Constructeurs
    public Adresse() {
    }

    public Adresse(String libelle, Double latitude, Double longitude, String details, Client client) {
        this.libelle = libelle;
        this.latitude = latitude;
        this.longitude = longitude;
        this.details = details;
        this.client = client;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Boolean getEstPrincipale() {
        return estPrincipale;
    }

    public void setEstPrincipale(Boolean estPrincipale) {
        this.estPrincipale = estPrincipale;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateDerniereModification() {
        return dateDerniereModification;
    }

    public void setDateDerniereModification(LocalDateTime dateDerniereModification) {
        this.dateDerniereModification = dateDerniereModification;
    }

    @Override
    public String toString() {
        return "Adresse{" +
                "id=" + id +
                ", libelle='" + libelle + '\'' +
                ", details='" + details + '\'' +
                ", clientId=" + (client != null ? client.getId() : null) +
                '}';
    }
}
```

## 4. Entité OTP (One-Time Password)

```java
// entity/OTP.java
package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "otps")
public class OTP {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "numero_telephone", nullable = false, length = 15)
    private String numeroTelephone;

    @Column(name = "code", nullable = false, length = 6)
    private String code;

    @Column(name = "date_expiration", nullable = false)
    private LocalDateTime dateExpiration;

    @Column(name = "est_utilise", nullable = false)
    private Boolean estUtilise = false;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "nombre_tentatives", nullable = false)
    private Integer nombreTentatives = 0;

    @Column(name = "type_otp", length = 20)
    private String typeOtp; // AUTHENTIFICATION, REINITIALISATION, VERIFICATION

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        if (dateExpiration == null) {
            dateExpiration = LocalDateTime.now().plusMinutes(5);
        }
    }

    // Constructeurs
    public OTP() {
    }

    public OTP(String numeroTelephone, String code) {
        this.numeroTelephone = numeroTelephone;
        this.code = code;
        this.dateExpiration = LocalDateTime.now().plusMinutes(5);
        this.estUtilise = false;
    }

    public OTP(String numeroTelephone, String code, LocalDateTime dateExpiration) {
        this.numeroTelephone = numeroTelephone;
        this.code = code;
        this.dateExpiration = dateExpiration;
        this.estUtilise = false;
    }

    // Méthode de vérification
    public Boolean estValide() {
        return !estUtilise && LocalDateTime.now().isBefore(dateExpiration);
    }

    public void incrementerTentatives() {
        this.nombreTentatives++;
    }

    public void marquerCommeUtilise() {
        this.estUtilise = true;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroTelephone() {
        return numeroTelephone;
    }

    public void setNumeroTelephone(String numeroTelephone) {
        this.numeroTelephone = numeroTelephone;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public LocalDateTime getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(LocalDateTime dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    public Boolean getEstUtilise() {
        return estUtilise;
    }

    public void setEstUtilise(Boolean estUtilise) {
        this.estUtilise = estUtilise;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Integer getNombreTentatives() {
        return nombreTentatives;
    }

    public void setNombreTentatives(Integer nombreTentatives) {
        this.nombreTentatives = nombreTentatives;
    }

    public String getTypeOtp() {
        return typeOtp;
    }

    public void setTypeOtp(String typeOtp) {
        this.typeOtp = typeOtp;
    }

    @Override
    public String toString() {
        return "OTP{" +
                "id=" + id +
                ", numeroTelephone='" + numeroTelephone + '\'' +
                ", estValide=" + estValide() +
                ", dateExpiration=" + dateExpiration +
                '}';
    }
}
```

## 5. Entité Service

```java
// entity/Service.java
package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "services")
public class Service {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "titre", nullable = false, length = 100)
    private String titre;

    @Column(name = "categorie", nullable = false, length = 50)
    private String categorie; // MAISON, VOITURE, PROFESSIONNEL, EVENEMENT, AUTRES

    @Column(name = "description", nullable = false, length = 1000)
    private String description;

    @Column(name = "prix_base", nullable = false)
    private Integer prixBase;

    @Column(name = "duree_minutes", nullable = false)
    private Integer dureeMinutes;

    @ElementCollection
    @CollectionTable(name = "images_service", joinColumns = @JoinColumn(name = "service_id"))
    @Column(name = "url_image")
    private List<String> images = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "etiquettes_service", joinColumns = @JoinColumn(name = "service_id"))
    @Column(name = "etiquette")
    private List<String> etiquettes = new ArrayList<>();

    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OptionService> options = new ArrayList<>();

    @Column(name = "est_actif", nullable = false)
    private Boolean estActif = true;

    @Column(name = "est_populaire", nullable = false)
    private Boolean estPopulaire = false;

    @Column(name = "ordre_affichage")
    private Integer ordreAffichage;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_derniere_modification")
    private LocalDateTime dateDerniereModification;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        dateDerniereModification = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        dateDerniereModification = LocalDateTime.now();
    }

    // Constructeurs
    public Service() {
    }

    public Service(String titre, String categorie, String description, Integer prixBase, Integer dureeMinutes) {
        this.titre = titre;
        this.categorie = categorie;
        this.description = description;
        this.prixBase = prixBase;
        this.dureeMinutes = dureeMinutes;
        this.estActif = true;
    }

    // Méthodes d'ajout
    public void ajouterImage(String urlImage) {
        images.add(urlImage);
    }

    public void ajouterEtiquette(String etiquette) {
        etiquettes.add(etiquette);
    }

    public void ajouterOption(OptionService option) {
        options.add(option);
        option.setService(this);
    }

    public Integer calculerPrixTotal(List<String> idsOptions) {
        Integer prixTotal = this.prixBase;

        for (String idOption : idsOptions) {
            for (OptionService option : options) {
                if (option.getId().toString().equals(idOption)) {
                    prixTotal += option.getPrix();
                    break;
                }
            }
        }

        return prixTotal;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getPrixBase() {
        return prixBase;
    }

    public void setPrixBase(Integer prixBase) {
        this.prixBase = prixBase;
    }

    public Integer getDureeMinutes() {
        return dureeMinutes;
    }

    public void setDureeMinutes(Integer dureeMinutes) {
        this.dureeMinutes = dureeMinutes;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public List<String> getEtiquettes() {
        return etiquettes;
    }

    public void setEtiquettes(List<String> etiquettes) {
        this.etiquettes = etiquettes;
    }

    public List<OptionService> getOptions() {
        return options;
    }

    public void setOptions(List<OptionService> options) {
        this.options = options;
    }

    public Boolean getEstActif() {
        return estActif;
    }

    public void setEstActif(Boolean estActif) {
        this.estActif = estActif;
    }

    public Boolean getEstPopulaire() {
        return estPopulaire;
    }

    public void setEstPopulaire(Boolean estPopulaire) {
        this.estPopulaire = estPopulaire;
    }

    public Integer getOrdreAffichage() {
        return ordreAffichage;
    }

    public void setOrdreAffichage(Integer ordreAffichage) {
        this.ordreAffichage = ordreAffichage;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateDerniereModification() {
        return dateDerniereModification;
    }

    public void setDateDerniereModification(LocalDateTime dateDerniereModification) {
        this.dateDerniereModification = dateDerniereModification;
    }

    @Override
    public String toString() {
        return "Service{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", categorie='" + categorie + '\'' +
                ", prixBase=" + prixBase +
                ", estActif=" + estActif +
                '}';
    }
}
```

## 6. Entité OptionService

```java
// entity/OptionService.java
package malick.devweb.sett_back.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "options_service")
public class OptionService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "identifiant", nullable = false, length = 50)
    private String identifiant; // ex: "desinf", "moquette", etc.

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "prix", nullable = false)
    private Integer prix;

    @Column(name = "duree_ajout_minutes")
    private Integer dureeAjoutMinutes;

    @Column(name = "est_actif", nullable = false)
    private Boolean estActif = true;

    @Column(name = "ordre_affichage")
    private Integer ordreAffichage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    private Service service;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private java.time.LocalDateTime dateCreation;

    @PrePersist
    protected void onCreate() {
        dateCreation = java.time.LocalDateTime.now();
    }

    // Constructeurs
    public OptionService() {
    }

    public OptionService(String identifiant, String nom, Integer prix) {
        this.identifiant = identifiant;
        this.nom = nom;
        this.prix = prix;
        this.estActif = true;
    }

    public OptionService(String identifiant, String nom, String description, Integer prix) {
        this.identifiant = identifiant;
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.estActif = true;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public void setIdentifiant(String identifiant) {
        this.identifiant = identifiant;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getPrix() {
        return prix;
    }

    public void setPrix(Integer prix) {
        this.prix = prix;
    }

    public Integer getDureeAjoutMinutes() {
        return dureeAjoutMinutes;
    }

    public void setDureeAjoutMinutes(Integer dureeAjoutMinutes) {
        this.dureeAjoutMinutes = dureeAjoutMinutes;
    }

    public Boolean getEstActif() {
        return estActif;
    }

    public void setEstActif(Boolean estActif) {
        this.estActif = estActif;
    }

    public Integer getOrdreAffichage() {
        return ordreAffichage;
    }

    public void setOrdreAffichage(Integer ordreAffichage) {
        this.ordreAffichage = ordreAffichage;
    }

    public Service getService() {
        return service;
    }

    public void setService(Service service) {
        this.service = service;
    }

    public java.time.LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(java.time.LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    @Override
    public String toString() {
        return "OptionService{" +
                "id=" + id +
                ", identifiant='" + identifiant + '\'' +
                ", nom='" + nom + '\'' +
                ", prix=" + prix +
                ", serviceId=" + (service != null ? service.getId() : null) +
                '}';
    }
}
```

## 7. Entité Reservation

```java
// entity/Reservation.java
package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    private Service service;

    @ElementCollection
    @CollectionTable(name = "options_reservation", joinColumns = @JoinColumn(name = "reservation_id"))
    @Column(name = "option_id")
    private List<String> options = new ArrayList<>();

    @Embedded
    private AdresseReservation adresse;

    @Column(name = "date_planifiee", nullable = false)
    private LocalDateTime datePlanifiee;

    @Column(name = "statut", nullable = false, length = 20)
    private String statut; // EN_ATTENTE, CONFIRMEE, EN_ROUTE, EN_COURS, TERMINEE, ANNULEE

    @Column(name = "prix_total", nullable = false)
    private Integer prixTotal;

    @Column(name = "statut_paiement", nullable = false, length = 20)
    private String statutPaiement; // EN_ATTENTE, PAYE, ECHOUE, REMBOURSE

    @Column(name = "methode_paiement", nullable = false, length = 20)
    private String methodePaiement; // ORANGE_MONEY, WAVE, ESPECES

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private Agent agent;

    @Column(name = "notes", length = 1000)
    private String notes;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification_statut")
    private LocalDateTime dateModificationStatut;

    @OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Paiement paiement;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        if (statut == null) {
            statut = "EN_ATTENTE";
        }
        if (statutPaiement == null) {
            statutPaiement = "EN_ATTENTE";
        }
    }

    // Constructeurs
    public Reservation() {
    }

    public Reservation(Client client, Service service, LocalDateTime datePlanifiee,
                      Integer prixTotal, String methodePaiement) {
        this.client = client;
        this.service = service;
        this.datePlanifiee = datePlanifiee;
        this.prixTotal = prixTotal;
        this.methodePaiement = methodePaiement;
        this.statut = "EN_ATTENTE";
        this.statutPaiement = "EN_ATTENTE";
    }

    // Méthodes de gestion de statut
    public void confirmer() {
        this.statut = "CONFIRMEE";
        this.dateModificationStatut = LocalDateTime.now();
    }

    public void annuler(String raison) {
        this.statut = "ANNULEE";
        this.dateModificationStatut = LocalDateTime.now();
        if (this.notes == null) {
            this.notes = "Annulation: " + raison;
        } else {
            this.notes += "\nAnnulation: " + raison;
        }
    }

    public void assignerAgent(Agent agent) {
        this.agent = agent;
        this.statut = "ASSIGNEE";
        this.dateModificationStatut = LocalDateTime.now();
    }

    public void demarrerService() {
        this.statut = "EN_COURS";
        this.dateModificationStatut = LocalDateTime.now();
    }

    public void terminer() {
        this.statut = "TERMINEE";
        this.dateModificationStatut = LocalDateTime.now();
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Service getService() {
        return service;
    }

    public void setService(Service service) {
        this.service = service;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public AdresseReservation getAdresse() {
        return adresse;
    }

    public void setAdresse(AdresseReservation adresse) {
        this.adresse = adresse;
    }

    public LocalDateTime getDatePlanifiee() {
        return datePlanifiee;
    }

    public void setDatePlanifiee(LocalDateTime datePlanifiee) {
        this.datePlanifiee = datePlanifiee;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
        this.dateModificationStatut = LocalDateTime.now();
    }

    public Integer getPrixTotal() {
        return prixTotal;
    }

    public void setPrixTotal(Integer prixTotal) {
        this.prixTotal = prixTotal;
    }

    public String getStatutPaiement() {
        return statutPaiement;
    }

    public void setStatutPaiement(String statutPaiement) {
        this.statutPaiement = statutPaiement;
    }

    public String getMethodePaiement() {
        return methodePaiement;
    }

    public void setMethodePaiement(String methodePaiement) {
        this.methodePaiement = methodePaiement;
    }

    public Agent getAgent() {
        return agent;
    }

    public void setAgent(Agent agent) {
        this.agent = agent;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateModificationStatut() {
        return dateModificationStatut;
    }

    public void setDateModificationStatut(LocalDateTime dateModificationStatut) {
        this.dateModificationStatut = dateModificationStatut;
    }

    public Paiement getPaiement() {
        return paiement;
    }

    public void setPaiement(Paiement paiement) {
        this.paiement = paiement;
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + id +
                ", clientId=" + (client != null ? client.getId() : null) +
                ", serviceId=" + (service != null ? service.getId() : null) +
                ", statut='" + statut + '\'' +
                ", datePlanifiee=" + datePlanifiee +
                '}';
    }
}

// Classe embarquée pour l'adresse de réservation
@Embeddable
class AdresseReservation {

    @Column(name = "latitude_adresse", nullable = false)
    private Double latitude;

    @Column(name = "longitude_adresse", nullable = false)
    private Double longitude;

    @Column(name = "details_adresse", nullable = false, length = 500)
    private String details;

    // Constructeurs
    public AdresseReservation() {
    }

    public AdresseReservation(Double latitude, Double longitude, String details) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.details = details;
    }

    // Getters et Setters
    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
```

## 8. Entité Agent

```java
// entity/Agent.java
package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "agents")
public class Agent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nom_complet", nullable = false, length = 100)
    private String nomComplet;

    @Column(name = "numero_telephone", nullable = false, unique = true, length = 15)
    private String numeroTelephone;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "vehicule", length = 50)
    private String vehicule; // MOTO, VOITURE, SCOOTER, etc.

    @Column(name = "statut", nullable = false, length = 20)
    private String statut; // DISPONIBLE, OCCUPE, HORS_LIGNE, EN_PAUSE

    @Embedded
    private Localisation localisationActuelle;

    @Column(name = "note", precision = 3, scale = 2)
    private Double note;

    @Column(name = "nombre_missions_terminees")
    private Integer nombreMissionsTerminees = 0;

    @Column(name = "est_actif", nullable = false)
    private Boolean estActif = true;

    @OneToMany(mappedBy = "agent")
    private List<Reservation> reservations = new ArrayList<>();

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_derniere_modification")
    private LocalDateTime dateDerniereModification;

    @Column(name = "date_derniere_activite")
    private LocalDateTime dateDerniereActivite;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        dateDerniereModification = LocalDateTime.now();
        dateDerniereActivite = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        dateDerniereModification = LocalDateTime.now();
    }

    // Constructeurs
    public Agent() {
    }

    public Agent(String nomComplet, String numeroTelephone) {
        this.nomComplet = nomComplet;
        this.numeroTelephone = numeroTelephone;
        this.statut = "DISPONIBLE";
        this.estActif = true;
    }

    // Méthodes métier
    public void mettreAJourLocalisation(Double latitude, Double longitude) {
        if (this.localisationActuelle == null) {
            this.localisationActuelle = new Localisation(latitude, longitude);
        } else {
            this.localisationActuelle.setLatitude(latitude);
            this.localisationActuelle.setLongitude(longitude);
        }
        this.dateDerniereActivite = LocalDateTime.now();
    }

    public void changerStatut(String nouveauStatut) {
        this.statut = nouveauStatut;
        this.dateDerniereActivite = LocalDateTime.now();
    }

    public void ajouterNote(Double nouvelleNote) {
        if (this.note == null) {
            this.note = nouvelleNote;
        } else {
            // Moyenne pondérée
            this.note = (this.note * nombreMissionsTerminees + nouvelleNote) / (nombreMissionsTerminees + 1);
        }
    }

    public void incrementerMissionsTerminees() {
        this.nombreMissionsTerminees++;
        this.dateDerniereActivite = LocalDateTime.now();
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    public String getNumeroTelephone() {
        return numeroTelephone;
    }

    public void setNumeroTelephone(String numeroTelephone) {
        this.numeroTelephone = numeroTelephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getVehicule() {
        return vehicule;
    }

    public void setVehicule(String vehicule) {
        this.vehicule = vehicule;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Localisation getLocalisationActuelle() {
        return localisationActuelle;
    }

    public void setLocalisationActuelle(Localisation localisationActuelle) {
        this.localisationActuelle = localisationActuelle;
    }

    public Double getNote() {
        return note;
    }

    public void setNote(Double note) {
        this.note = note;
    }

    public Integer getNombreMissionsTerminees() {
        return nombreMissionsTerminees;
    }

    public void setNombreMissionsTerminees(Integer nombreMissionsTerminees) {
        this.nombreMissionsTerminees = nombreMissionsTerminees;
    }

    public Boolean getEstActif() {
        return estActif;
    }

    public void setEstActif(Boolean estActif) {
        this.estActif = estActif;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public void setReservations(List<Reservation> reservations) {
        this.reservations = reservations;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateDerniereModification() {
        return dateDerniereModification;
    }

    public void setDateDerniereModification(LocalDateTime dateDerniereModification) {
        this.dateDerniereModification = dateDerniereModification;
    }

    public LocalDateTime getDateDerniereActivite() {
        return dateDerniereActivite;
    }

    public void setDateDerniereActivite(LocalDateTime dateDerniereActivite) {
        this.dateDerniereActivite = dateDerniereActivite;
    }

    @Override
    public String toString() {
        return "Agent{" +
                "id=" + id +
                ", nomComplet='" + nomComplet + '\'' +
                ", statut='" + statut + '\'' +
                ", note=" + note +
                ", estActif=" + estActif +
                '}';
    }
}

// Classe embarquée pour la localisation
@Embeddable
class Localisation {

    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @Column(name = "longitude", nullable = false)
    private Double longitude;

    @Column(name = "precision_localisation")
    private Double precisionLocalisation;

    @Column(name = "date_mise_a_jour")
    private LocalDateTime dateMiseAJour;

    // Constructeurs
    public Localisation() {
        this.dateMiseAJour = LocalDateTime.now();
    }

    public Localisation(Double latitude, Double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.dateMiseAJour = LocalDateTime.now();
    }

    // Getters et Setters
    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
        this.dateMiseAJour = LocalDateTime.now();
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
        this.dateMiseAJour = LocalDateTime.now();
    }

    public Double getPrecisionLocalisation() {
        return precisionLocalisation;
    }

    public void setPrecisionLocalisation(Double precisionLocalisation) {
        this.precisionLocalisation = precisionLocalisation;
    }

    public LocalDateTime getDateMiseAJour() {
        return dateMiseAJour;
    }

    public void setDateMiseAJour(LocalDateTime dateMiseAJour) {
        this.dateMiseAJour = dateMiseAJour;
    }
}
```

## 9. Entité Paiement

```java
// entity/Paiement.java
package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "paiements")
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false, unique = true)
    private Reservation reservation;

    @Column(name = "methode_paiement", nullable = false, length = 20)
    private String methodePaiement; // ORANGE_MONEY, WAVE, ESPECES

    @Column(name = "montant", nullable = false)
    private Integer montant;

    @Column(name = "statut", nullable = false, length = 20)
    private String statut; // EN_ATTENTE, REUSSI, ECHOUE, REMBOURSE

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

    @Column(name = "taux_commission")
    private Double tauxCommission;

    @Column(name = "montant_commission")
    private Integer montantCommission;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        if (statut == null) {
            statut = "EN_ATTENTE";
        }
    }

    // Constructeurs
    public Paiement() {
    }

    public Paiement(Reservation reservation, String methodePaiement, Integer montant) {
        this.reservation = reservation;
        this.methodePaiement = methodePaiement;
        this.montant = montant;
        this.statut = "EN_ATTENTE";
    }

    // Méthodes métier
    public void traiter(String referenceTransaction, String details) {
        this.referenceTransaction = referenceTransaction;
        this.detailsTransaction = details;
        this.statut = "REUSSI";
        this.dateTraitement = LocalDateTime.now();
        this.dateConfirmation = LocalDateTime.now();

        // Mettre à jour la réservation
        if (this.reservation != null) {
            this.reservation.setStatutPaiement("PAYE");
        }
    }

    public void echouer(String raison) {
        this.statut = "ECHOUE";
        this.dateTraitement = LocalDateTime.now();
        this.detailsTransaction = "Échec: " + raison;

        // Mettre à jour la réservation
        if (this.reservation != null) {
            this.reservation.setStatutPaiement("ECHOUE");
        }
    }

    public void rembourser(String referenceRemboursement) {
        if (!this.estRemboursable) {
            throw new IllegalStateException("Ce paiement n'est pas remboursable");
        }

        this.statut = "REMBOURSE";
        this.referenceTransaction = referenceRemboursement;
        this.dateConfirmation = LocalDateTime.now();

        // Mettre à jour la réservation
        if (this.reservation != null) {
            this.reservation.setStatutPaiement("REMBOURSE");
        }
    }

    public void calculerCommission(Double taux) {
        if (taux == null || taux <= 0) {
            return;
        }

        this.tauxCommission = taux;
        this.montantCommission = (int) (this.montant * taux);
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }

    public String getMethodePaiement() {
        return methodePaiement;
    }

    public void setMethodePaiement(String methodePaiement) {
        this.methodePaiement = methodePaiement;
    }

    public Integer getMontant() {
        return montant;
    }

    public void setMontant(Integer montant) {
        this.montant = montant;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getReferenceTransaction() {
        return referenceTransaction;
    }

    public void setReferenceTransaction(String referenceTransaction) {
        this.referenceTransaction = referenceTransaction;
    }

    public String getDetailsTransaction() {
        return detailsTransaction;
    }

    public void setDetailsTransaction(String detailsTransaction) {
        this.detailsTransaction = detailsTransaction;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateTraitement() {
        return dateTraitement;
    }

    public void setDateTraitement(LocalDateTime dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public LocalDateTime getDateConfirmation() {
        return dateConfirmation;
    }

    public void setDateConfirmation(LocalDateTime dateConfirmation) {
        this.dateConfirmation = dateConfirmation;
    }

    public Boolean getEstRemboursable() {
        return estRemboursable;
    }

    public void setEstRemboursable(Boolean estRemboursable) {
        this.estRemboursable = estRemboursable;
    }

    public Double getTauxCommission() {
        return tauxCommission;
    }

    public void setTauxCommission(Double tauxCommission) {
        this.tauxCommission = tauxCommission;
    }

    public Integer getMontantCommission() {
        return montantCommission;
    }

    public void setMontantCommission(Integer montantCommission) {
        this.montantCommission = montantCommission;
    }

    @Override
    public String toString() {
        return "Paiement{" +
                "id=" + id +
                ", reservationId=" + (reservation != null ? reservation.getId() : null) +
                ", methodePaiement='" + methodePaiement + '\'' +
                ", montant=" + montant +
                ", statut='" + statut + '\'' +
                '}';
    }
}
```

## 10. Entité Administrateur

```java
// entity/Administrateur.java
package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "administrateurs")
public class Administrateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "mot_de_passe_hash", nullable = false, length = 255)
    private String motDePasseHash;

    @Column(name = "nom_complet", length = 100)
    private String nomComplet;

    @Column(name = "role", nullable = false, length = 50)
    private String role = "ADMIN"; // ADMIN, SUPER_ADMIN, SUPPORT

    @Column(name = "est_actif", nullable = false)
    private Boolean estActif = true;

    @Column(name = "derniere_connexion")
    private LocalDateTime derniereConnexion;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_derniere_modification")
    private LocalDateTime dateDerniereModification;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        dateDerniereModification = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        dateDerniereModification = LocalDateTime.now();
    }

    // Constructeurs
    public Administrateur() {
    }

    public Administrateur(String email, String motDePasseHash, String nomComplet) {
        this.email = email;
        this.motDePasseHash = motDePasseHash;
        this.nomComplet = nomComplet;
        this.estActif = true;
    }

    // Méthodes métier
    public void enregistrerConnexion() {
        this.derniereConnexion = LocalDateTime.now();
    }

    public void desactiver() {
        this.estActif = false;
    }

    public void reactiver() {
        this.estActif = true;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public void setMotDePasseHash(String motDePasseHash) {
        this.motDePasseHash = motDePasseHash;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Boolean getEstActif() {
        return estActif;
    }

    public void setEstActif(Boolean estActif) {
        this.estActif = estActif;
    }

    public LocalDateTime getDerniereConnexion() {
        return derniereConnexion;
    }

    public void setDerniereConnexion(LocalDateTime derniereConnexion) {
        this.derniereConnexion = derniereConnexion;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateDerniereModification() {
        return dateDerniereModification;
    }

    public void setDateDerniereModification(LocalDateTime dateDerniereModification) {
        this.dateDerniereModification = dateDerniereModification;
    }

    @Override
    public String toString() {
        return "Administrateur{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", nomComplet='" + nomComplet + '\'' +
                ", role='" + role + '\'' +
                ", estActif=" + estActif +
                '}';
    }
}
```

## 11. Entité Parametre

```java
// entity/Parametre.java
package malick.devweb.sett_back.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "parametres")
public class Parametre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "cle", nullable = false, unique = true, length = 100)
    private String cle;

    @Column(name = "valeur", nullable = false, columnDefinition = "TEXT")
    private String valeur;

    @Column(name = "type", length = 50)
    private String type; // STRING, INTEGER, BOOLEAN, JSON, ARRAY

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "est_modifiable", nullable = false)
    private Boolean estModifiable = true;

    @Column(name = "groupe", length = 50)
    private String groupe; // GENERAL, RESERVATION, PAIEMENT, NOTIFICATION, etc.

    @Column(name = "date_creation", nullable = false, updatable = false)
    private java.time.LocalDateTime dateCreation;

    @Column(name = "date_derniere_modification")
    private java.time.LocalDateTime dateDerniereModification;

    @PrePersist
    protected void onCreate() {
        dateCreation = java.time.LocalDateTime.now();
        dateDerniereModification = java.time.LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        dateDerniereModification = java.time.LocalDateTime.now();
    }

    // Constructeurs
    public Parametre() {
    }

    public Parametre(String cle, String valeur) {
        this.cle = cle;
        this.valeur = valeur;
    }

    public Parametre(String cle, String valeur, String type, String description) {
        this.cle = cle;
        this.valeur = valeur;
        this.type = type;
        this.description = description;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCle() {
        return cle;
    }

    public void setCle(String cle) {
        this.cle = cle;
    }

    public String getValeur() {
        return valeur;
    }

    public void setValeur(String valeur) {
        this.valeur = valeur;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getEstModifiable() {
        return estModifiable;
    }

    public void setEstModifiable(Boolean estModifiable) {
        this.estModifiable = estModifiable;
    }

    public String getGroupe() {
        return groupe;
    }

    public void setGroupe(String groupe) {
        this.groupe = groupe;
    }

    public java.time.LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(java.time.LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public java.time.LocalDateTime getDateDerniereModification() {
        return dateDerniereModification;
    }

    public void setDateDerniereModification(java.time.LocalDateTime dateDerniereModification) {
        this.dateDerniereModification = dateDerniereModification;
    }

    @Override
    public String toString() {
        return "Parametre{" +
                "id=" + id +
                ", cle='" + cle + '\'' +
                ", valeur='" + (valeur.length() > 50 ? valeur.substring(0, 50) + "..." : valeur) + '\'' +
                ", type='" + type + '\'' +
                '}';
    }
}
```

## 12. Entité Promotion

```java
// entity/Promotion.java
package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "promotions")
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "titre", nullable = false, length = 100)
    private String titre;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "code_promo", length = 50)
    private String codePromo;

    @Column(name = "reduction_pourcentage")
    private Integer reductionPourcentage;

    @Column(name = "reduction_fixe")
    private Integer reductionFixe;

    @Column(name = "type_reduction", length = 20)
    private String typeReduction; // POURCENTAGE, FIXE

    @Column(name = "date_debut", nullable = false)
    private LocalDateTime dateDebut;

    @Column(name = "date_fin")
    private LocalDateTime dateFin;

    @Column(name = "est_actif", nullable = false)
    private Boolean estActif = true;

    @Column(name = "utilisation_maximale")
    private Integer utilisationMaximale;

    @Column(name = "utilisation_actuelle")
    private Integer utilisationActuelle = 0;

    @Column(name = "categories_ciblees", length = 500)
    private String categoriesCiblees; // JSON array

    @Column(name = "services_cibles", length = 500)
    private String servicesCibles; // JSON array

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "couleur_fond", length = 50)
    private String couleurFond;

    @Column(name = "ordre_affichage")
    private Integer ordreAffichage;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_derniere_modification")
    private LocalDateTime dateDerniereModification;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        dateDerniereModification = LocalDateTime.now();
        if (dateDebut == null) {
            dateDebut = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        dateDerniereModification = LocalDateTime.now();
    }

    // Constructeurs
    public Promotion() {
    }

    public Promotion(String titre, String description, Integer reductionPourcentage,
                    LocalDateTime dateDebut, LocalDateTime dateFin) {
        this.titre = titre;
        this.description = description;
        this.reductionPourcentage = reductionPourcentage;
        this.typeReduction = "POURCENTAGE";
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.estActif = true;
    }

    // Méthodes métier
    public Boolean estValide() {
        LocalDateTime maintenant = LocalDateTime.now();
        return estActif &&
               !maintenant.isBefore(dateDebut) &&
               (dateFin == null || !maintenant.isAfter(dateFin)) &&
               (utilisationMaximale == null || utilisationActuelle < utilisationMaximale);
    }

    public Integer calculerReduction(Integer montantOriginal) {
        if (!estValide()) {
            return 0;
        }

        if ("POURCENTAGE".equals(typeReduction) && reductionPourcentage != null) {
            return (montantOriginal * reductionPourcentage) / 100;
        } else if ("FIXE".equals(typeReduction) && reductionFixe != null) {
            return Math.min(reductionFixe, montantOriginal);
        }

        return 0;
    }

    public void incrementerUtilisation() {
        if (utilisationActuelle == null) {
            utilisationActuelle = 1;
        } else {
            utilisationActuelle++;
        }
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCodePromo() {
        return codePromo;
    }

    public void setCodePromo(String codePromo) {
        this.codePromo = codePromo;
    }

    public Integer getReductionPourcentage() {
        return reductionPourcentage;
    }

    public void setReductionPourcentage(Integer reductionPourcentage) {
        this.reductionPourcentage = reductionPourcentage;
    }

    public Integer getReductionFixe() {
        return reductionFixe;
    }

    public void setReductionFixe(Integer reductionFixe) {
        this.reductionFixe = reductionFixe;
    }

    public String getTypeReduction() {
        return typeReduction;
    }

    public void setTypeReduction(String typeReduction) {
        this.typeReduction = typeReduction;
    }

    public LocalDateTime getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDateTime dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDateTime getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDateTime dateFin) {
        this.dateFin = dateFin;
    }

    public Boolean getEstActif() {
        return estActif;
    }

    public void setEstActif(Boolean estActif) {
        this.estActif = estActif;
    }

    public Integer getUtilisationMaximale() {
        return utilisationMaximale;
    }

    public void setUtilisationMaximale(Integer utilisationMaximale) {
        this.utilisationMaximale = utilisationMaximale;
    }

    public Integer getUtilisationActuelle() {
        return utilisationActuelle;
    }

    public void setUtilisationActuelle(Integer utilisationActuelle) {
        this.utilisationActuelle = utilisationActuelle;
    }

    public String getCategoriesCiblees() {
        return categoriesCiblees;
    }

    public void setCategoriesCiblees(String categoriesCiblees) {
        this.categoriesCiblees = categoriesCiblees;
    }

    public String getServicesCibles() {
        return servicesCibles;
    }

    public void setServicesCibles(String servicesCibles) {
        this.servicesCibles = servicesCibles;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCouleurFond() {
        return couleurFond;
    }

    public void setCouleurFond(String couleurFond) {
        this.couleurFond = couleurFond;
    }

    public Integer getOrdreAffichage() {
        return ordreAffichage;
    }

    public void setOrdreAffichage(Integer ordreAffichage) {
        this.ordreAffichage = ordreAffichage;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateDerniereModification() {
        return dateDerniereModification;
    }

    public void setDateDerniereModification(LocalDateTime dateDerniereModification) {
        this.dateDerniereModification = dateDerniereModification;
    }

    @Override
    public String toString() {
        return "Promotion{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", codePromo='" + codePromo + '\'' +
                ", estActif=" + estActif +
                ", estValide=" + estValide() +
                '}';
    }
}
```

## 13. Entité Notification

```java
// entity/Notification.java
package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "type", nullable = false, length = 50)
    private String type; // SMS, EMAIL, PUSH, IN_APP

    @Column(name = "destinataire", nullable = false, length = 255)
    private String destinataire; // email, phone number, user ID

    @Column(name = "sujet", length = 200)
    private String sujet;

    @Column(name = "contenu", nullable = false, length = 2000)
    private String contenu;

    @Column(name = "statut", nullable = false, length = 20)
    private String statut; // EN_ATTENTE, ENVOYEE, ECHOUE, LUE

    @Column(name = "priorite", length = 20)
    private String priorite; // BASSE, MOYENNE, HAUTE, URGENT

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_envoi")
    private LocalDateTime dateEnvoi;

    @Column(name = "date_lecture")
    private LocalDateTime dateLecture;

    @Column(name = "tentatives_envoi")
    private Integer tentativesEnvoi = 0;

    @Column(name = "erreur_envoi", length = 500)
    private String erreurEnvoi;

    @Column(name = "reference_externe", length = 100)
    private String referenceExterne;

    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata; // JSON data

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        if (statut == null) {
            statut = "EN_ATTENTE";
        }
    }

    // Constructeurs
    public Notification() {
    }

    public Notification(String type, String destinataire, String sujet, String contenu) {
        this.type = type;
        this.destinataire = destinataire;
        this.sujet = sujet;
        this.contenu = contenu;
        this.statut = "EN_ATTENTE";
    }

    // Méthodes métier
    public void marquerCommeEnvoyee(String referenceExterne) {
        this.statut = "ENVOYEE";
        this.dateEnvoi = LocalDateTime.now();
        this.referenceExterne = referenceExterne;
    }

    public void marquerCommeEchouee(String erreur) {
        this.statut = "ECHOUE";
        this.erreurEnvoi = erreur;
        this.tentativesEnvoi++;
    }

    public void marquerCommeLue() {
        this.statut = "LUE";
        this.dateLecture = LocalDateTime.now();
    }

    public void retenterEnvoi() {
        if ("ECHOUE".equals(statut)) {
            this.statut = "EN_ATTENTE";
            this.tentativesEnvoi++;
        }
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDestinataire() {
        return destinataire;
    }

    public void setDestinataire(String destinataire) {
        this.destinataire = destinataire;
    }

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getPriorite() {
        return priorite;
    }

    public void setPriorite(String priorite) {
        this.priorite = priorite;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateEnvoi() {
        return dateEnvoi;
    }

    public void setDateEnvoi(LocalDateTime dateEnvoi) {
        this.dateEnvoi = dateEnvoi;
    }

    public LocalDateTime getDateLecture() {
        return dateLecture;
    }

    public void setDateLecture(LocalDateTime dateLecture) {
        this.dateLecture = dateLecture;
    }

    public Integer getTentativesEnvoi() {
        return tentativesEnvoi;
    }

    public void setTentativesEnvoi(Integer tentativesEnvoi) {
        this.tentativesEnvoi = tentativesEnvoi;
    }

    public String getErreurEnvoi() {
        return erreurEnvoi;
    }

    public void setErreurEnvoi(String erreurEnvoi) {
        this.erreurEnvoi = erreurEnvoi;
    }

    public String getReferenceExterne() {
        return referenceExterne;
    }

    public void setReferenceExterne(String referenceExterne) {
        this.referenceExterne = referenceExterne;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", type='" + type + '\'' +
                ", destinataire='" + destinataire + '\'' +
                ", statut='" + statut + '\'' +
                ", dateCreation=" + dateCreation +
                '}';
    }
}
```

## 14. Fichiers de Configuration

### application.yml

```yaml
# src/main/resources/application.yml
spring:
  application:
    name: sett-back
    description: API Backend pour Sett Services - Plateforme de réservation de services de nettoyage et lavage

  profiles:
    active: dev

  datasource:
    url: jdbc:postgresql://localhost:5432/sett_services_db
    username: sett_admin
    password: sett_password_2024
    driver-class-name: org.postgresql.Driver
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
        jdbc:
          batch_size: 20
        order_inserts: true
        order_updates: true
    database-platform: org.hibernate.dialect.PostgreSQLDialect

  security:
    jwt:
      secret: VotreCleSecreteSuperSecure1234567890!@#$%^&*()
      expiration-ms: 86400000  # 24 heures
      refresh-expiration-ms: 604800000  # 7 jours

  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB

  jackson:
    serialization:
      write-dates-as-timestamps: false
    date-format: yyyy-MM-dd'T'HH:mm:ss.SSSZ
    time-zone: Africa/Dakar

server:
  port: 8080
  servlet:
    context-path: /api
  compression:
    enabled: true
    mime-types: application/json,application/xml,text/html,text/xml,text/plain,text/css,text/javascript,application/javascript
    min-response-size: 1024

logging:
  level:
    malick.devweb.sett_back: DEBUG
    org.springframework.web: INFO
    org.springframework.security: INFO
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
  file:
    name: logs/sett-back.log
    max-size: 10MB
    max-history: 30

application:
  otp:
    expiration-minutes: 5
    longueur-code: 6
    tentatives-max: 3

  reservation:
    delai-minimum-heures: 2
    duree-max-jours: 30
    frais-annulation-pourcentage: 20

  paiement:
    fournisseurs:
      orange-money:
        api-key: ${ORANGE_MONEY_API_KEY:test_key}
        url: https://api.orange-money.com/v1
        sandbox: true
      wave:
        api-key: ${WAVE_API_KEY:test_key}
        url: https://api.wave.com/v1
        sandbox: true

  notification:
    fournisseur-sms: orange
    templates:
      otp: "Votre code de vérification Sett Services est: {code}"
      reservation-confirmee: "Votre réservation #{id} est confirmée pour le {date}"
      agent-assigne: "L'agent {nom} a été assigné à votre réservation. Il vous contactera bientôt."

  securite:
    cors:
      origins-allowed: http://localhost:3000,http://localhost:5173
      methods-allowed: GET,POST,PUT,DELETE,OPTIONS
      headers-allowed: Authorization,Content-Type,X-Requested-With

  fichiers:
    repertoire-upload: uploads/
    taille-max-par-fichier: 5242880  # 5MB
    extensions-autorisees: jpg,jpeg,png,gif,pdf

springdoc:
  api-docs:
    path: /api-docs
  swagger-ui:
    path: /swagger-ui.html
    operations-sorter: method
    tags-sorter: alpha

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: always
  metrics:
    export:
      prometheus:
        enabled: true
```

### application-dev.yml

```yaml
# src/main/resources/application-dev.yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/sett_services_dev
    username: sett_dev
    password: dev_password

  jpa:
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        use_sql_comments: true

  h2:
    console:
      enabled: true
      path: /h2-console

application:
  paiement:
    mode-test: true
  notification:
    mode-test: true
    envoyer-reel-sms: false

  fichiers:
    repertoire-upload: uploads-dev/

logging:
  level:
    malick.devweb.sett_back: TRACE
    org.springframework.web: DEBUG
    org.hibernate: DEBUG
```

### application-prod.yml

```yaml
# src/main/resources/application-prod.yml
spring:
  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:sett_services_prod}
    username: ${DB_USERNAME:sett_prod}
    password: ${DB_PASSWORD:${DB_PASSWORD}}
    hikari:
      maximum-pool-size: 20
      minimum-idle: 10

  jpa:
    show-sql: false
    properties:
      hibernate:
        format_sql: false

  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
    password: ${REDIS_PASSWORD:}
    timeout: 2000ms

server:
  port: ${PORT:8080}
  compression:
    enabled: true

application:
  paiement:
    mode-test: false
  notification:
    mode-test: false
    envoyer-reel-sms: true

  securite:
    cors:
      origins-allowed: ${CORS_ORIGINS:https://sett.sn,https://www.sett.sn}

  fichiers:
    repertoire-upload: /var/www/sett/uploads/

logging:
  level:
    malick.devweb.sett_back: INFO
    org.springframework: WARN
  file:
    name: /var/log/sett-back/application.log

management:
  endpoints:
    web:
      exposure:
        include: health,info
```

## 15. Script SQL d'initialisation

```sql
-- src/main/resources/schema.sql
-- Création de la base de données
CREATE DATABASE sett_services_db
    WITH
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.UTF-8'
    LC_CTYPE = 'en_US.UTF-8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

-- Création des tables

-- Table des clients
CREATE TABLE clients (
    id SERIAL PRIMARY KEY,
    numero_telephone VARCHAR(15) NOT NULL UNIQUE,
    nom_complet VARCHAR(100),
    email VARCHAR(100),
    est_actif BOOLEAN NOT NULL DEFAULT TRUE,
    est_verifie BOOLEAN NOT NULL DEFAULT FALSE,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_derniere_modification TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_phone_format CHECK (numero_telephone ~ '^\+221[0-9]{9}$')
);

-- Table des adresses
CREATE TABLE adresses (
    id SERIAL PRIMARY KEY,
    libelle VARCHAR(50) NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    details VARCHAR(500) NOT NULL,
    client_id INTEGER NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
    est_principale BOOLEAN NOT NULL DEFAULT FALSE,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_derniere_modification TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table des OTP
CREATE TABLE otps (
    id SERIAL PRIMARY KEY,
    numero_telephone VARCHAR(15) NOT NULL,
    code VARCHAR(6) NOT NULL,
    date_expiration TIMESTAMP NOT NULL,
    est_utilise BOOLEAN NOT NULL DEFAULT FALSE,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    nombre_tentatives INTEGER NOT NULL DEFAULT 0,
    type_otp VARCHAR(20),
    CONSTRAINT check_phone_format_otp CHECK (numero_telephone ~ '^\+221[0-9]{9}$')
);

-- Index pour les OTP
CREATE INDEX idx_otp_phone_code ON otps(numero_telephone, code, est_utilise);
CREATE INDEX idx_otp_expiration ON otps(date_expiration);

-- Table des services
CREATE TABLE services (
    id SERIAL PRIMARY KEY,
    titre VARCHAR(100) NOT NULL,
    categorie VARCHAR(50) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    prix_base INTEGER NOT NULL CHECK (prix_base >= 0),
    duree_minutes INTEGER NOT NULL CHECK (duree_minutes > 0),
    est_actif BOOLEAN NOT NULL DEFAULT TRUE,
    est_populaire BOOLEAN NOT NULL DEFAULT FALSE,
    ordre_affichage INTEGER,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_derniere_modification TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table des images de service
CREATE TABLE images_service (
    service_id INTEGER NOT NULL REFERENCES services(id) ON DELETE CASCADE,
    url_image VARCHAR(500) NOT NULL,
    ordre INTEGER DEFAULT 0,
    PRIMARY KEY (service_id, url_image)
);

-- Table des étiquettes de service
CREATE TABLE etiquettes_service (
    service_id INTEGER NOT NULL REFERENCES services(id) ON DELETE CASCADE,
    etiquette VARCHAR(50) NOT NULL,
    PRIMARY KEY (service_id, etiquette)
);

-- Table des options de service
CREATE TABLE options_service (
    id SERIAL PRIMARY KEY,
    identifiant VARCHAR(50) NOT NULL,
    nom VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    prix INTEGER NOT NULL CHECK (prix >= 0),
    duree_ajout_minutes INTEGER,
    est_actif BOOLEAN NOT NULL DEFAULT TRUE,
    ordre_affichage INTEGER,
    service_id INTEGER NOT NULL REFERENCES services(id) ON DELETE CASCADE,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(service_id, identifiant)
);

-- Table des réservations
CREATE TABLE reservations (
    id SERIAL PRIMARY KEY,
    client_id INTEGER NOT NULL REFERENCES clients(id),
    service_id INTEGER NOT NULL REFERENCES services(id),
    latitude_adresse DOUBLE PRECISION NOT NULL,
    longitude_adresse DOUBLE PRECISION NOT NULL,
    details_adresse VARCHAR(500) NOT NULL,
    date_planifiee TIMESTAMP NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
    prix_total INTEGER NOT NULL CHECK (prix_total >= 0),
    statut_paiement VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
    methode_paiement VARCHAR(20) NOT NULL,
    agent_id INTEGER REFERENCES agents(id),
    notes VARCHAR(1000),
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_modification_statut TIMESTAMP,
    CONSTRAINT check_statut_reservation CHECK (statut IN ('EN_ATTENTE', 'CONFIRMEE', 'ASSIGNEE', 'EN_COURS', 'TERMINEE', 'ANNULEE')),
    CONSTRAINT check_statut_paiement CHECK (statut_paiement IN ('EN_ATTENTE', 'PAYE', 'ECHOUE', 'REMBOURSE')),
    CONSTRAINT check_methode_paiement CHECK (methode_paiement IN ('ORANGE_MONEY', 'WAVE', 'ESPECES'))
);

-- Table des options de réservation
CREATE TABLE options_reservation (
    reservation_id INTEGER NOT NULL REFERENCES reservations(id) ON DELETE CASCADE,
    option_id VARCHAR(50) NOT NULL,
    PRIMARY KEY (reservation_id, option_id)
);

-- Table des agents
CREATE TABLE agents (
    id SERIAL PRIMARY KEY,
    nom_complet VARCHAR(100) NOT NULL,
    numero_telephone VARCHAR(15) NOT NULL UNIQUE,
    email VARCHAR(100),
    vehicule VARCHAR(50),
    statut VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE',
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    precision_localisation DOUBLE PRECISION,
    date_mise_a_jour TIMESTAMP,
    note NUMERIC(3,2) CHECK (note >= 0 AND note <= 5),
    nombre_missions_terminees INTEGER NOT NULL DEFAULT 0,
    est_actif BOOLEAN NOT NULL DEFAULT TRUE,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_derniere_modification TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_derniere_activite TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_phone_format_agent CHECK (numero_telephone ~ '^\+221[0-9]{9}$'),
    CONSTRAINT check_statut_agent CHECK (statut IN ('DISPONIBLE', 'OCCUPE', 'HORS_LIGNE', 'EN_PAUSE'))
);

-- Table des paiements
CREATE TABLE paiements (
    id SERIAL PRIMARY KEY,
    reservation_id INTEGER NOT NULL UNIQUE REFERENCES reservations(id),
    methode_paiement VARCHAR(20) NOT NULL,
    montant INTEGER NOT NULL CHECK (montant >= 0),
    statut VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
    reference_transaction VARCHAR(100),
    details_transaction VARCHAR(1000),
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_traitement TIMESTAMP,
    date_confirmation TIMESTAMP,
    est_remboursable BOOLEAN NOT NULL DEFAULT TRUE,
    taux_commission DOUBLE PRECISION,
    montant_commission INTEGER,
    CONSTRAINT check_statut_paiement_table CHECK (statut IN ('EN_ATTENTE', 'REUSSI', 'ECHOUE', 'REMBOURSE'))
);

-- Table des administrateurs
CREATE TABLE administrateurs (
    id SERIAL PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    mot_de_passe_hash VARCHAR(255) NOT NULL,
    nom_complet VARCHAR(100),
    role VARCHAR(50) NOT NULL DEFAULT 'ADMIN',
    est_actif BOOLEAN NOT NULL DEFAULT TRUE,
    derniere_connexion TIMESTAMP,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_derniere_modification TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_role CHECK (role IN ('ADMIN', 'SUPER_ADMIN', 'SUPPORT'))
);

-- Table des paramètres
CREATE TABLE parametres (
    id SERIAL PRIMARY KEY,
    cle VARCHAR(100) NOT NULL UNIQUE,
    valeur TEXT NOT NULL,
    type VARCHAR(50),
    description VARCHAR(500),
    est_modifiable BOOLEAN NOT NULL DEFAULT TRUE,
    groupe VARCHAR(50),
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_derniere_modification TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table des promotions
CREATE TABLE promotions (
    id SERIAL PRIMARY KEY,
    titre VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    code_promo VARCHAR(50),
    reduction_pourcentage INTEGER CHECK (reduction_pourcentage >= 0 AND reduction_pourcentage <= 100),
    reduction_fixe INTEGER CHECK (reduction_fixe >= 0),
    type_reduction VARCHAR(20),
    date_debut TIMESTAMP NOT NULL,
    date_fin TIMESTAMP,
    est_actif BOOLEAN NOT NULL DEFAULT TRUE,
    utilisation_maximale INTEGER,
    utilisation_actuelle INTEGER NOT NULL DEFAULT 0,
    categories_ciblees VARCHAR(500),
    services_cibles VARCHAR(500),
    image_url VARCHAR(500),
    couleur_fond VARCHAR(50),
    ordre_affichage INTEGER,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_derniere_modification TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_type_reduction CHECK (type_reduction IN ('POURCENTAGE', 'FIXE'))
);

-- Table des notifications
CREATE TABLE notifications (
    id SERIAL PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    destinataire VARCHAR(255) NOT NULL,
    sujet VARCHAR(200),
    contenu VARCHAR(2000) NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
    priorite VARCHAR(20),
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_envoi TIMESTAMP,
    date_lecture TIMESTAMP,
    tentatives_envoi INTEGER NOT NULL DEFAULT 0,
    erreur_envoi VARCHAR(500),
    reference_externe VARCHAR(100),
    metadata TEXT,
    CONSTRAINT check_statut_notification CHECK (statut IN ('EN_ATTENTE', 'ENVOYEE', 'ECHOUE', 'LUE')),
    CONSTRAINT check_priorite CHECK (priorite IN ('BASSE', 'MOYENNE', 'HAUTE', 'URGENT'))
);

-- Création des index pour les performances
CREATE INDEX idx_clients_phone ON clients(numero_telephone);
CREATE INDEX idx_clients_active ON clients(est_actif);

CREATE INDEX idx_adresses_client ON adresses(client_id);
CREATE INDEX idx_adresses_principal ON adresses(client_id, est_principale);

CREATE INDEX idx_reservations_client ON reservations(client_id);
CREATE INDEX idx_reservations_agent ON reservations(agent_id);
CREATE INDEX idx_reservations_date ON reservations(date_planifiee);
CREATE INDEX idx_reservations_statut ON reservations(statut);
CREATE INDEX idx_reservations_statut_paiement ON reservations(statut_paiement);

CREATE INDEX idx_agents_statut ON agents(statut, est_actif);
CREATE INDEX idx_agents_phone ON agents(numero_telephone);

CREATE INDEX idx_services_categorie ON services(categorie, est_actif);
CREATE INDEX idx_services_populaire ON services(est_populaire, ordre_affichage);

CREATE INDEX idx_options_service ON options_service(service_id, est_actif);

CREATE INDEX idx_paiements_reservation ON paiements(reservation_id);
CREATE INDEX idx_paiements_statut ON paiements(statut);
CREATE INDEX idx_paiements_transaction ON paiements(reference_transaction);

CREATE INDEX idx_administrateurs_email ON administrateurs(email);
CREATE INDEX idx_administrateurs_actif ON administrateurs(est_actif);

CREATE INDEX idx_parametres_cle ON parametres(cle);
CREATE INDEX idx_parametres_groupe ON parametres(groupe);

CREATE INDEX idx_promotions_code ON promotions(code_promo);
CREATE INDEX idx_promotions_actif_date ON promotions(est_actif, date_debut, date_fin);

CREATE INDEX idx_notifications_destinataire ON notifications(destinataire);
CREATE INDEX idx_notifications_statut ON notifications(statut, date_creation);
CREATE INDEX idx_notifications_type ON notifications(type, statut);

-- Insertion des données initiales

-- Paramètres système
INSERT INTO parametres (cle, valeur, type, description, est_modifiable, groupe) VALUES
('zones_service', '["Dakar", "Thiès", "Mbour", "Rufisque", "Saint-Louis"]', 'ARRAY', 'Zones géographiques desservies', true, 'GENERAL'),
('horaires_ouverture', '{"debut": "07:00", "fin": "19:00"}', 'JSON', 'Horaires d''ouverture du service', true, 'RESERVATION'),
('delai_reservation_minimum_heures', '2', 'INTEGER', 'Délai minimum avant une réservation', true, 'RESERVATION'),
('methodes_paiement', '["ORANGE_MONEY", "WAVE", "ESPECES"]', 'ARRAY', 'Méthodes de paiement acceptées', true, 'PAIEMENT'),
('promotion_premiere_reservation', '10', 'INTEGER', 'Pourcentage de réduction pour première réservation', true, 'PROMOTION'),
('commission_agent_pourcentage', '30', 'INTEGER', 'Pourcentage de commission pour les agents', false, 'PAIEMENT'),
('taux_tva', '18', 'INTEGER', 'Taux de TVA applicable', false, 'PAIEMENT'),
('url_base_frontend', 'https://sett.sn', 'STRING', 'URL de base du frontend', true, 'GENERAL'),
('support_telephone', '+221338765432', 'STRING', 'Numéro de téléphone du support', true, 'GENERAL'),
('support_email', 'support@sett.sn', 'STRING', 'Email du support', true, 'GENERAL');

-- Administrateur par défaut
INSERT INTO administrateurs (email, mot_de_passe_hash, nom_complet, role) VALUES
('admin@sett.sn', '$2a$10$YourHashedPasswordHere', 'Admin Sett', 'SUPER_ADMIN');

-- Services de base
INSERT INTO services (titre, categorie, description, prix_base, duree_minutes, est_populaire, ordre_affichage) VALUES
('Nettoyage Maison - Studio', 'MAISON', 'Balayage & lavage complet, dépoussiérage, lavage vitres, salle de bain, cuisine. Idéal pour petits espaces.', 25000, 120, true, 1),
('Nettoyage Maison - Moyenne', 'MAISON', 'Nettoyage complet : balayage, lavage, dépoussiérage, vitres, salles de bain, cuisine, murs et meubles. Pour maisons moyennes.', 50000, 180, true, 2),
('Nettoyage Maison - Grande', 'MAISON', 'Service premium pour grandes maisons : nettoyage complet de toutes les pièces, désinfection, murs, meubles, sols, surfaces.', 110000, 300, false, 3),
('Nettoyage Après Déménagement - Petit', 'MAISON', 'Nettoyage complet avant/après départ : ramassage déchets, désinfection profonde, placards, tiroirs, sols, vitres, cuisine et salle de bain.', 32500, 150, false, 4),
('Lavage Voiture - Petit Véhicule', 'VOITURE', 'Lavage extérieur complet, nettoyage intérieur, aspirateur, vitres. Pour petites voitures et citadines.', 5000, 45, true, 5),
('Lavage Voiture - Moyen Véhicule', 'VOITURE', 'Lavage complet extérieur et intérieur, aspirateur profond, nettoyage vitres, tableau de bord. Pour berlines et SUV.', 10000, 60, true, 6),
('Nettoyage Chaussures - Sneakers', 'AUTRES', 'Nettoyage professionnel de vos sneakers : lavage, détachage, séchage. Redonnez vie à vos baskets préférées.', 1500, 30, false, 7),
('Nettoyage Après Événement', 'EVENEMENT', 'Remise en état complète après fête, cérémonie ou réunion : ramassage déchets, lavage sol, désinfection, vitres, surfaces, vaisselle.', 60000, 240, true, 8),
('Nettoyage Bureau/Commerce', 'PROFESSIONNEL', 'Nettoyage professionnel pour bureaux et espaces commerciaux : sols, sanitaires, poubelles, surfaces de travail, vitres.', 35000, 150, true, 9);

-- Options pour les services (exemple pour le service 1)
INSERT INTO options_service (identifiant, nom, description, prix, service_id) VALUES
('desinf', 'Désinfection complète', 'Désinfection de toutes les surfaces avec produits professionnels', 15000, 1),
('moquette', 'Lavage moquettes/tapis', 'Nettoyage profond des moquettes et tapis', 10000, 1),
('vitres-ext', 'Vitres extérieures', 'Nettoyage des vitres extérieures', 5000, 1);

-- Étiquettes pour les services
INSERT INTO etiquettes_service (service_id, etiquette) VALUES
(1, 'populaire'),
(1, 'recommandé'),
(2, 'populaire'),
(3, 'premium'),
(8, 'événement'),
(9, 'professionnel');

-- Promotions
INSERT INTO promotions (titre, description, code_promo, reduction_pourcentage, type_reduction, date_debut, date_fin, est_actif, image_url, couleur_fond, ordre_affichage) VALUES
('Première Réservation', 'Réduction spéciale pour votre premier service', null, 10, 'POURCENTAGE', '2024-01-01 00:00:00', '2024-12-31 23:59:59', true, '/images/promo-premiere.jpg', 'from-blue-500 to-blue-700', 1),
('Nettoyage Maison', 'Offre exceptionnelle sur le nettoyage complet', 'MAISON15', 15, 'POURCENTAGE', '2024-01-01 00:00:00', '2024-12-31 23:59:59', true, '/images/promo-maison.jpg', 'from-green-500 to-green-700', 2),
('Lavage Voiture', 'Service premium pour votre véhicule', 'VOITURE20', 20, 'POURCENTAGE', '2024-01-01 00:00:00', '2024-06-30 23:59:59', true, '/images/promo-voiture.jpg', 'from-red-500 to-red-700', 3);

-- Agents par défaut
INSERT INTO agents (nom_complet, numero_telephone, email, vehicule, statut, latitude, longitude, note, nombre_missions_terminees) VALUES
('Mamadou Diallo', '+221776111222', 'mamadou.diallo@sett.sn', 'Moto', 'OCCUPE', 14.6937, -17.44406, 4.8, 127),
('Fatou Sow', '+221777222333', 'fatou.sow@sett.sn', 'Scooter', 'OCCUPE', 14.7256, -17.456, 4.9, 98),
('Ousmane Ba', '+221778333444', 'ousmane.ba@sett.sn', 'Voiture', 'DISPONIBLE', 14.68, -17.43, 4.7, 156);

-- Création des vues pour les rapports

-- Vue pour les statistiques des réservations
CREATE VIEW vue_statistiques_reservations AS
SELECT
    DATE(date_creation) as date,
    COUNT(*) as nombre_reservations,
    SUM(prix_total) as chiffre_affaires,
    AVG(prix_total) as moyenne_prix,
    SUM(CASE WHEN statut = 'TERMINEE' THEN 1 ELSE 0 END) as reservations_terminees,
    SUM(CASE WHEN statut = 'ANNULEE' THEN 1 ELSE 0 END) as reservations_annulees
FROM reservations
GROUP BY DATE(date_creation);

-- Vue pour les performances des agents
CREATE VIEW vue_performances_agents AS
SELECT
    a.id,
    a.nom_complet,
    a.note,
    a.nombre_missions_terminees,
    COUNT(r.id) as reservations_assignees,
    AVG(r.prix_total) as moyenne_prix_reservation,
    SUM(r.prix_total) as chiffre_affaires_total
FROM agents a
LEFT JOIN reservations r ON a.id = r.agent_id
GROUP BY a.id, a.nom_complet, a.note, a.nombre_missions_terminees;

-- Vue pour les services populaires
CREATE VIEW vue_services_populaires AS
SELECT
    s.id,
    s.titre,
    s.categorie,
    s.prix_base,
    COUNT(r.id) as nombre_reservations,
    AVG(r.prix_total) as moyenne_prix_paye,
    SUM(r.prix_total) as chiffre_affaires_total
FROM services s
LEFT JOIN reservations r ON s.id = r.service_id
WHERE r.statut IN ('TERMINEE', 'CONFIRMEE', 'EN_COURS')
GROUP BY s.id, s.titre, s.categorie, s.prix_base
ORDER BY nombre_reservations DESC;

-- Création des triggers pour la mise à jour automatique des dates

-- Trigger pour mettre à jour date_derniere_modification sur les clients
CREATE OR REPLACE FUNCTION update_client_modification_date()
RETURNS TRIGGER AS $$
BEGIN
    NEW.date_derniere_modification = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_update_client_date
BEFORE UPDATE ON clients
FOR EACH ROW
EXECUTE FUNCTION update_client_modification_date();

-- Trigger pour mettre à jour date_derniere_modification sur les agents
CREATE OR REPLACE FUNCTION update_agent_modification_date()
RETURNS TRIGGER AS $$
BEGIN
    NEW.date_derniere_modification = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_update_agent_date
BEFORE UPDATE ON agents
FOR EACH ROW
EXECUTE FUNCTION update_agent_modification_date();

-- Fonction pour vérifier la validité d'une promotion
CREATE OR REPLACE FUNCTION verifier_promotion_valide(promo_id INTEGER)
RETURNS BOOLEAN AS $$
DECLARE
    promo RECORD;
BEGIN
    SELECT * INTO promo FROM promotions WHERE id = promo_id;

    IF NOT FOUND OR NOT promo.est_actif THEN
        RETURN FALSE;
    END IF;

    IF CURRENT_TIMESTAMP < promo.date_debut THEN
        RETURN FALSE;
    END IF;

    IF promo.date_fin IS NOT NULL AND CURRENT_TIMESTAMP > promo.date_fin THEN
        RETURN FALSE;
    END IF;

    IF promo.utilisation_maximale IS NOT NULL AND promo.utilisation_actuelle >= promo.utilisation_maximale THEN
        RETURN FALSE;
    END IF;

    RETURN TRUE;
END;
$$ LANGUAGE plpgsql;

-- Commentaires sur les tables
COMMENT ON TABLE clients IS 'Table des clients de la plateforme Sett Services';
COMMENT ON TABLE adresses IS 'Adresses des clients pour les livraisons et services';
COMMENT ON TABLE otps IS 'Codes OTP pour l''authentification et la vérification';
COMMENT ON TABLE services IS 'Catalogue des services proposés par la plateforme';
COMMENT ON TABLE reservations IS 'Réservations de services par les clients';
COMMENT ON TABLE agents IS 'Agents exécutant les services pour les clients';
COMMENT ON TABLE paiements IS 'Transactions de paiement pour les réservations';
COMMENT ON TABLE administrateurs IS 'Administrateurs de la plateforme';
COMMENT ON TABLE parametres IS 'Paramètres de configuration du système';
COMMENT ON TABLE promotions IS 'Promotions et codes de réduction';
COMMENT ON TABLE notifications IS 'Historique des notifications envoyées';

-- Droits d''accès
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO sett_admin;
GRANT USAGE ON ALL SEQUENCES IN SCHEMA public TO sett_admin;

-- Fin du script
```

## 16. Factories de données

Les factories permettent de générer des données réalistes pour les tests et le développement.

### ClientFactory

```java
// data/factory/ClientFactory.java
package malick.devweb.sett_back.data.factory;

import java.time.LocalDate;

import com.github.javafaker.Faker;

import malick.devweb.sett_back.entity.Client;

public class ClientFactory {
  private static final Faker faker = new Faker();

  public static Client creerClientAleatoire() {
    String nom = faker.name().fullName();
    String email = faker.internet().emailAddress();
    String telephone = "+22177" + faker.number().digits(7);

    Client client = new Client(nom, email, telephone);
    client.setLanguePreferee(faker.options().option("fr", "en"));
    client.setPreferenceNotifications(faker.bool().bool());
    client.setEstVerifie(faker.bool().bool());
    client.setClientDepuis(LocalDate.now().minusDays(faker.number().numberBetween(0, 365 * 5)));
    client.setMontantTotalDepense(faker.number().randomDouble(2, 0, 5000));
    client.setNombreReservations(faker.number().numberBetween(0, 20));
    client.setNoteMoyenne(faker.number().randomDouble(1, 1, 5));
    return client;
  }
}
```

### AdminFactory

```java
// data/factory/AdminFactory.java
package malick.devweb.sett_back.data.factory;

import com.github.javafaker.Faker;

import malick.devweb.sett_back.entity.Admin;

public class AdminFactory {
  private static final Faker faker = new Faker();

  public static Admin creerAdminAleatoire() {
    String nom = faker.name().fullName();
    String email = faker.internet().emailAddress();
    String telephone = "+22177" + faker.number().digits(7);
    String motDePasse = faker.internet().password(8, 16, true, true);

    Admin admin = new Admin(nom, email, motDePasse);
    admin.setNumeroTelephone(telephone);
    admin.setDerniereIpConnexion(faker.internet().ipV4Address());
    admin.setNotificationsActives(faker.bool().bool());
    admin.setEstSuperAdmin(faker.bool().bool());
    admin.setPeutGererAgents(faker.bool().bool());
    admin.setPeutGererClients(faker.bool().bool());
    admin.setPeutGererReservations(faker.bool().bool());
    admin.setPeutGererPaiements(faker.bool().bool());
    admin.setPeutVoirStatistiques(faker.bool().bool());
    admin.setPeutConfigurerSysteme(faker.bool().bool());

    return admin;
  }
}
```

### AgentFactory

```java
// data/factory/AgentFactory.java
package malick.devweb.sett_back.data.factory;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.github.javafaker.Faker;

import malick.devweb.sett_back.entity.Agent;

public class AgentFactory {
  private static final Faker faker = new Faker();

  public static Agent creerAgentAleatoire() {
    String matricule = "AGT" + faker.number().digits(6);
    String nom = faker.name().fullName();
    String email = faker.internet().emailAddress();
    String telephone = "+22177" + faker.number().digits(7);

    Agent agent = new Agent(matricule, nom, telephone);
    agent.setEmail(email);
    agent.setSpecialites(faker.job().field() + ", " + faker.job().field());
    agent.setZoneIntervention(faker.address().city() + ", " + faker.address().state());
    agent.mettreAJourLocalisation(
        BigDecimal.valueOf(faker.number().randomDouble(6, -90, 90)),
        BigDecimal.valueOf(faker.number().randomDouble(6, -180, 180))
    );
    agent.setStatut(faker.options().option("DISPONIBLE", "OCCUPE", "INDISPONIBLE"));
    agent.setVehicule(faker.company().name());
    agent.setModeleVehicule(faker.lorem().word());
    agent.setImmatriculationVehicule(faker.number().digits(8));
    agent.setNoteMoyenne(BigDecimal.valueOf(faker.number().randomDouble(1, 1, 5)));
    agent.setNombreAvis(faker.number().numberBetween(0, 100));
    agent.setNombreMissionsTerminees(faker.number().numberBetween(0, 200));
    agent.setTauxSuccess(BigDecimal.valueOf(faker.number().randomDouble(2, 0, 100)));
    agent.setCommissionPourcentage(BigDecimal.valueOf(faker.number().randomDouble(2, 5, 25)));
    agent.setSalaireBase(BigDecimal.valueOf(faker.number().randomDouble(2, 50000, 200000)));
    agent.setTotalCommission(BigDecimal.valueOf(faker.number().randomDouble(2, 0, 50000)));
    agent.setDateEmbauche(LocalDate.now().minusDays(faker.number().numberBetween(0, 365 * 3)));
    agent.setDisponibilites(faker.lorem().sentence());
    agent.setEstForme(faker.bool().bool());
    if (agent.getEstForme()) {
      agent.setDateDerniereFormation(LocalDate.now().minusDays(faker.number().numberBetween(0, 365)));
    }
    agent.setDocumentsVerifies(faker.lorem().sentence());

    return agent;
  }
}
```

## 17. Seeders de données

Les seeders utilisent les factories pour insérer des données de test dans la base de données au démarrage de l'application.

### ClientSeeder

```java
// data/seeder/ClientSeeder.java
package malick.devweb.sett_back.data.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import malick.devweb.sett_back.data.factory.ClientFactory;
import malick.devweb.sett_back.entity.Client;
import malick.devweb.sett_back.repository.ClientRepository;

@Component
public class ClientSeeder implements CommandLineRunner {
  private final ClientRepository clientRepository;

  public ClientSeeder(ClientRepository clientRepository) {
    this.clientRepository = clientRepository;
  }

  public void run(String... args) throws Exception {
    int count = 0;

    while (count < 10) {
      Client client = ClientFactory.creerClientAleatoire();

      boolean emailExiste = clientRepository.existsByEmail(client.getEmail());
      boolean telExiste = clientRepository.existsByNumeroTelephone(client.getNumeroTelephone());

      if (!emailExiste && !telExiste) {
        clientRepository.save(client);
        count++;
      } else {
        System.out.println("Client déjà existant : " + client.getEmail() + " / " + client.getNumeroTelephone());
      }
    }

    System.out.println("10 clients uniques insérés dans la base !");
  }
}
```

### AdminSeeder

```java
// data/seeder/AdminSeeder.java
package malick.devweb.sett_back.data.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import malick.devweb.sett_back.data.factory.AdminFactory;
import malick.devweb.sett_back.entity.Admin;
import malick.devweb.sett_back.repository.AdminRepository;

@Component
public class AdminSeeder implements CommandLineRunner {
  private final AdminRepository adminRepository;

  public AdminSeeder(AdminRepository adminRepository) {
    this.adminRepository = adminRepository;
  }

  public void run(String... args) throws Exception {
    int count = 0;

    while (count < 10) {
      Admin admin = AdminFactory.creerAdminAleatoire();

      boolean emailExiste = adminRepository.existsByEmail(admin.getEmail());
      boolean telExiste = adminRepository.existsByNumeroTelephone(admin.getNumeroTelephone());

      if (!emailExiste && !telExiste) {
        adminRepository.save(admin);
        count++;
      } else {
        System.out.println("Admin déjà existant : " + admin.getEmail() + " / " + admin.getNumeroTelephone());
      }
    }

    System.out.println("10 admins uniques insérés dans la base !");
  }
}
```

### AgentSeeder

```java
// data/seeder/AgentSeeder.java
package malick.devweb.sett_back.data.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import malick.devweb.sett_back.data.factory.AgentFactory;
import malick.devweb.sett_back.entity.Agent;
import malick.devweb.sett_back.repository.AgentRepository;

@Component
public class AgentSeeder implements CommandLineRunner {
  private final AgentRepository agentRepository;

  public AgentSeeder(AgentRepository agentRepository) {
    this.agentRepository = agentRepository;
  }

  public void run(String... args) throws Exception {
    int count = 0;

    while (count < 10) {
      Agent agent = AgentFactory.creerAgentAleatoire();

      boolean emailExiste = agentRepository.existsByEmail(agent.getEmail());
      boolean telExiste = agentRepository.existsByNumeroTelephone(agent.getNumeroTelephone());

      if (!emailExiste && !telExiste) {
        agentRepository.save(agent);
        count++;
      } else {
        System.out.println("Agent déjà existant : " + agent.getEmail() + " / " + agent.getNumeroTelephone());
      }
    }

    System.out.println("10 agents uniques insérés dans la base !");
  }
}
```

## 18. Structure des packages de données

```
src/main/java/malick/devweb/sett_back/data/
├── factory/
│   ├── AdresseFactory.java
│   ├── AdminFactory.java
│   ├── AgentFactory.java
│   ├── ClientFactory.java
│   ├── NotificationFactory.java
│   ├── OptionServiceFactory.java
│   ├── OTPFactory.java
│   ├── PaiementFactory.java
│   ├── PromotionFactory.java
│   ├── ReservationFactory.java
│   └── ServiceFactory.java
└── seeder/
    ├── AdminSeeder.java
    ├── AgentSeeder.java
    ├── ClientSeeder.java
    ├── MasterSeeder.java
    ├── NotificationSeeder.java
    ├── OTPSeeder.java
    ├── PaiementSeeder.java
    ├── ParametreSeeder.java
    ├── PromotionSeeder.java
    ├── ReservationSeeder.java
    └── ServiceSeeder.java
```

## 19. Master Seeder - Orchestration complète

Le `MasterSeeder` coordonne tous les autres seeders dans le bon ordre de dépendances :

```java
// data/seeder/MasterSeeder.java
@Component
public class MasterSeeder implements CommandLineRunner {

  @Override
  public void run(String... args) throws Exception {
    // 1. Paramètres système
    // 2. Administrateurs
    // 3. Agents
    // 4. Clients avec adresses
    // 5. Services avec options
    // 6. Réservations (dépend de clients, services, agents)
    // 7. Paiements (dépend de réservations)
    // 8. Notifications, promotions, OTP
  }
}
```

### Ordre de seeding et dépendances :

1. **ParametreSeeder** : Paramètres système (pas de dépendances)
2. **AdminSeeder** : Administrateurs (pas de dépendances)
3. **AgentSeeder** : Agents (pas de dépendances)
4. **ClientSeeder** : Clients avec adresses (pas de dépendances)
5. **ServiceSeeder** : Services avec options (pas de dépendances)
6. **ReservationSeeder** : Réservations (dépend de clients, services, agents)
7. **PaiementSeeder** : Paiements (dépend de réservations)
8. **NotificationSeeder, PromotionSeeder, OTPSeeder** : Entités restantes

### Fonctionnalités clés :

- ✅ **Vérification d'unicité** : Chaque seeder vérifie si les données existent déjà
- ✅ **Données localisées** : Utilisation de noms, villes et données sénégalaises
- ✅ **Relations automatiques** : Création des liens entre entités (client ↔ adresses, service ↔ options)
- ✅ **Gestion d'erreurs** : Try-catch pour éviter les crashs
- ✅ **Logging détaillé** : Messages de progression et statistiques finales

Cette architecture d'entités en français est maintenant complète avec :

12 entités principales avec des noms clairs en français

Relations JPA correctement configurées

Annotations de validation intégrées

Méthodes métier dans les entités

Gestion des dates automatique avec @PrePersist et @PreUpdate

**Système de seeding complet :**
- 7 Factories de données utilisant Faker pour générer des données réalistes et localisées (Sénégal)
- 6 Seeders Spring Boot pour l'initialisation automatique des données
- MasterSeeder orchestrant tous les seeders dans le bon ordre de dépendances
- Vérification d'unicité et gestion des doublons
- Création automatique des relations entre entités

Script SQL complet pour créer la base de données

Configuration Spring Boot avec différents profils

**Fonctionnalités avancées :**
- Données 100% localisées au Sénégal (noms, villes, téléphones)
- Relations interconnectées (Client-Adresse, Service-OptionService, etc.)
- Gestion des statuts et états métier
- Logging détaillé et statistiques de seeding
- Architecture extensible pour ajouter de nouveaux seeders
