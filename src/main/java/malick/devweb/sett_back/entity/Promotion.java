package malick.devweb.sett_back.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

import malick.devweb.sett_back.entity.enums.TypeReduction;

@Entity
@Table(name = "promotions")
@Getter
@Setter
@NoArgsConstructor // OBLIGATOIRE pour JPA
@AllArgsConstructor
public class Promotion {

    // =======================
    // IDENTIFIANT
    // =======================
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =======================
    // INFORMATIONS PRINCIPALES
    // =======================
    @Column(nullable = false, length = 100)
    private String titre;

    @Column(length = 500)
    private String description;

    @Column(name = "code_promo", length = 50, unique = true)
    private String codePromo;

    // =======================
    // RÉDUCTION
    // =======================
    @Column(name = "reduction_pourcentage")
    private Double reductionPourcentage;

    @Column(name = "reduction_fixe")
    private Double reductionFixe;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_reduction", nullable = false)
    private TypeReduction typeReduction = TypeReduction.POURCENTAGE;

    // =======================
    // VALIDITÉ
    // =======================
    @Column(name = "date_debut", nullable = false)
    private LocalDateTime dateDebut;

    @Column(name = "date_fin")
    private LocalDateTime dateFin;

    @Column(name = "est_actif", nullable = false)
    private Boolean estActif = true;

    // =======================
    // UTILISATION
    // =======================
    @Column(name = "utilisation_maximale")
    private Integer utilisationMaximale;

    @Column(name = "utilisation_actuelle", nullable = false)
    private Integer utilisationActuelle = 0;

    // =======================
    // CIBLAGE
    // =======================
    @Column(name = "categories_ciblees", length = 500)
    private String categoriesCiblees;

    @Column(name = "services_cibles", length = 500)
    private String servicesCibles;

    @Column(name = "clients_cibles", length = 2000)
    private String clientsCibles;

    // =======================
    // OPTIONS
    // =======================
    @Column(name = "montant_minimum")
    private Double montantMinimum;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "couleur_fond", length = 50)
    private String couleurFond;

    @Column(name = "ordre_affichage")
    private Integer ordreAffichage;

    // =======================
    // AUDIT
    // =======================
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Column(name = "createur_id")
    private String createurId;

    // =======================
    // CALLBACKS JPA
    // =======================
    @PrePersist
    protected void onCreate() {
        this.dateCreation = LocalDateTime.now();
        this.dateModification = LocalDateTime.now();

        if (this.dateDebut == null) {
            this.dateDebut = LocalDateTime.now();
        }

        if (this.codePromo == null || this.codePromo.isBlank()) {
            this.codePromo = generateCodePromo();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.dateModification = LocalDateTime.now();
    }

    // =======================
    // CONSTRUCTEUR MÉTIER
    // =======================
    public Promotion(
            String titre,
            String description,
            Double reductionPourcentage,
            LocalDateTime dateDebut,
            LocalDateTime dateFin
    ) {
        this.titre = titre;
        this.description = description;
        this.reductionPourcentage = reductionPourcentage;
        this.typeReduction = TypeReduction.POURCENTAGE;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.estActif = true;
        this.utilisationActuelle = 0;
    }

    // =======================
    // MÉTHODES MÉTIER (PRO)
    // =======================
    public boolean estValide() {
        LocalDateTime maintenant = LocalDateTime.now();

        return Boolean.TRUE.equals(estActif)
                && !maintenant.isBefore(dateDebut)
                && (dateFin == null || !maintenant.isAfter(dateFin))
                && (utilisationMaximale == null || utilisationActuelle < utilisationMaximale);
    }

    public double calculerReduction(double montantOriginal) {
        if (!estValide()) {
            return 0;
        }

        if (typeReduction == TypeReduction.POURCENTAGE && reductionPourcentage != null) {
            return montantOriginal * (reductionPourcentage / 100);
        }

        if (typeReduction == TypeReduction.FIXE && reductionFixe != null) {
            return Math.min(reductionFixe, montantOriginal);
        }

        return 0;
    }

    public void incrementerUtilisation() {
        this.utilisationActuelle++;
    }

    public void activer() {
        this.estActif = true;
    }

    public void desactiver() {
        this.estActif = false;
    }

    // =======================
    // MÉTHODE PRIVÉE
    // =======================
    private String generateCodePromo() {
        return "PROMO-" + System.currentTimeMillis();
    }
}
