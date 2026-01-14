package malick.devweb.sett_back.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "services")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Service {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "titre", nullable = false, length = 100)
    private String titre;

    @Column(name = "categorie", nullable = false, length = 50)
    private String categorie;

    @Column(name = "description", nullable = false, length = 1000)
    private String description;

    @Column(name = "prix_base", nullable = false)
    private Double prixBase;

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

    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL)
    private List<Reservation> reservations = new ArrayList<>();

    @Column(name = "est_actif", nullable = false)
    private Boolean estActif = true;

    @Column(name = "est_populaire", nullable = false)
    private Boolean estPopulaire = false;

    @Column(name = "ordre_affichage")
    private Integer ordreAffichage;

    @Column(name = "conditions_specifiques", length = 2000)
    private String conditionsSpecifiques;

    @Column(name = "equipement_fourni", length = 1000)
    private String equipementFourni;

    @Column(name = "preparation_requise", length = 1000)
    private String preparationRequise;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Column(name = "createur_id")
    private String createurId;

    // ============================
    // Hooks JPA pour création et mise à jour
    // ============================
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        dateModification = LocalDateTime.now();
        if (estActif == null) estActif = true;
        if (estPopulaire == null) estPopulaire = false;
        if (images == null) images = new ArrayList<>();
        if (etiquettes == null) etiquettes = new ArrayList<>();
        if (options == null) options = new ArrayList<>();
        if (reservations == null) reservations = new ArrayList<>();
    }

    @PreUpdate
    protected void onUpdate() {
        dateModification = LocalDateTime.now();
    }

    // ============================
    // Constructeurs personnalisés
    // ============================
    public Service(String titre, String categorie, String description, Double prixBase, Integer dureeMinutes) {
        this.titre = titre;
        this.categorie = categorie;
        this.description = description;
        this.prixBase = prixBase;
        this.dureeMinutes = dureeMinutes;
        this.estActif = true;
        this.estPopulaire = false;
        this.images = new ArrayList<>();
        this.etiquettes = new ArrayList<>();
        this.options = new ArrayList<>();
        this.reservations = new ArrayList<>();
    }

    // ============================
    // Méthodes métier
    // ============================
    public void ajouterImage(String urlImage) {
        if (images == null) images = new ArrayList<>();
        images.add(urlImage);
    }

    public void ajouterEtiquette(String etiquette) {
        if (etiquettes == null) etiquettes = new ArrayList<>();
        etiquettes.add(etiquette);
    }

    public void ajouterOption(OptionService option) {
        if (options == null) options = new ArrayList<>();
        options.add(option);
        option.setService(this);
    }

    public Double calculerPrixTotal(List<Long> idsOptions) {
        double prixTotal = this.prixBase != null ? this.prixBase : 0.0;
        if (idsOptions != null && !idsOptions.isEmpty() && options != null) {
            for (Long idOption : idsOptions) {
                for (OptionService option : options) {
                    if (option.getId().equals(idOption)) {
                        prixTotal += option.getPrix() != null ? option.getPrix() : 0.0;
                        break;
                    }
                }
            }
        }
        return prixTotal;
    }

    public Integer calculerDureeTotale(List<Long> idsOptions) {
        int dureeTotale = this.dureeMinutes != null ? this.dureeMinutes : 0;
        if (idsOptions != null && !idsOptions.isEmpty() && options != null) {
            for (Long idOption : idsOptions) {
                for (OptionService option : options) {
                    if (option.getId().equals(idOption) && option.getDureeAjoutMinutes() != null) {
                        dureeTotale += option.getDureeAjoutMinutes();
                    }
                }
            }
        }
        return dureeTotale;
    }
}
