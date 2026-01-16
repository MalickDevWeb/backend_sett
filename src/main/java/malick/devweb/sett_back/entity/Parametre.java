package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import lombok.*;
import malick.devweb.sett_back.entity.enums.GroupeParametreEnum;
import malick.devweb.sett_back.entity.enums.TypeParametreEnum;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "parametres")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Parametre {

    @Id
    @GeneratedValue
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
    private UUID id;

    @Column(name = "cle", nullable = false, unique = true, length = 100)
    private String cle;

    @Column(name = "valeur", nullable = false, columnDefinition = "TEXT")
    private String valeur;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private TypeParametreEnum type;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "est_modifiable", nullable = false)
    private Boolean estModifiable = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "groupe", nullable = false, length = 30)
    private GroupeParametreEnum groupe;

    @Column(name = "valeur_par_defaut", columnDefinition = "TEXT")
    private String valeurParDefaut;

    @Column(name = "options_possibles", columnDefinition = "TEXT")
    private String optionsPossibles; // JSON

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Column(name = "modifie_par", length = 100)
    private String modifiePar;

    // ======================
    // JPA Hooks
    // ======================
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        dateModification = LocalDateTime.now();

        if (valeur == null && valeurParDefaut != null) {
            valeur = valeurParDefaut;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        dateModification = LocalDateTime.now();
    }

    // ======================
    // Constructeur métier
    // ======================
    public Parametre(
            String cle,
            String valeur,
            TypeParametreEnum type,
            GroupeParametreEnum groupe,
            String description
    ) {
        this.cle = cle;
        this.valeur = valeur;
        this.type = type;
        this.groupe = groupe;
        this.description = description;
        this.estModifiable = true;
    }

    // ======================
    // Méthodes utilitaires
    // ======================
    public Integer asInteger() {
        try {
            return Integer.valueOf(valeur);
        } catch (Exception e) {
            return null;
        }
    }

    public Double asDouble() {
        try {
            return Double.valueOf(valeur);
        } catch (Exception e) {
            return null;
        }
    }

    public Boolean asBoolean() {
        return Boolean.parseBoolean(valeur);
    }

    public boolean estNumerique() {
        return type == TypeParametreEnum.INTEGER || type == TypeParametreEnum.DOUBLE;
    }
}
