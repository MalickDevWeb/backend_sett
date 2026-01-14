package malick.devweb.sett_back.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "adresses")
@Data
@NoArgsConstructor
@AllArgsConstructor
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

    @Column(name = "ville", length = 100)
    private String ville;

    @Column(name = "quartier", length = 100)
    private String quartier;

    @Column(name = "rue", length = 200)
    private String rue;

    @Column(name = "est_principale", nullable = false)
    private Boolean estPrincipale = false;

    @Column(name = "instructions_supplementaires", length = 1000)
    private String instructionsSupplementaires;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        dateModification = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        dateModification = LocalDateTime.now();
    }

    // Constructeurs supplémentaires
    public Adresse(String libelle, Double latitude, Double longitude,
                  String details, Client client) {
        this.libelle = libelle;
        this.latitude = latitude;
        this.longitude = longitude;
        this.details = details;
        this.client = client;
        this.estPrincipale = false;
    }
}
