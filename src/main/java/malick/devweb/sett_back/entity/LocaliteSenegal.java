package malick.devweb.sett_back.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "localites_senegal")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocaliteSenegal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String ville;

    @Column
    private String quartier;

    @Column
    private String commune;

    @Column
    private String region;

    @Column
    private String departement;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @Column
    private String osmId; // ID OpenStreetMap pour référence

    @Column
    private String type; // city, town, village, suburb, etc.
}
