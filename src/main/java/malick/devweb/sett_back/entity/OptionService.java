package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "options_service")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OptionService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "identifiant", nullable = false, length = 50)
    private String identifiant;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "prix", nullable = false)
    private Double prix;

    @Column(name = "duree_ajout_minutes")
    private Integer dureeAjoutMinutes;

    @Column(name = "est_actif", nullable = false)
    private Boolean estActif = true;

    @Column(name = "ordre_affichage")
    private Integer ordreAffichage;

    @Column(name = "icone", length = 100)
    private String icone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    private Service service;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    // ============================
    // Hooks JPA
    // ============================
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        if (estActif == null) estActif = true;
    }

    @PreUpdate
    protected void onUpdate() {
        dateModification = LocalDateTime.now();
    }

    // ============================
    // Constructeur personnalisé
    // ============================
    public OptionService(String identifiant, String nom, Double prix, Service service) {
        this.identifiant = identifiant;
        this.nom = nom;
        this.prix = prix;
        this.service = service;
        this.estActif = true;
    }

    // ============================
    // Méthodes métier
    // ============================
    public void activer() {
        this.estActif = true;
    }

    public void desactiver() {
        this.estActif = false;
    }
}
