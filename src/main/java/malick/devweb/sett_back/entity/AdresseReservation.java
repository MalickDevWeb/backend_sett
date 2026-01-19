package malick.devweb.sett_back.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdresseReservation {

  @Column(name = "latitude_adresse", nullable = false)
  private Double latitude;

  @Column(name = "longitude_adresse", nullable = false)
  private Double longitude;

  @Column(name = "details_adresse", nullable = false, length = 500)
  private String details;

  @Column(name = "ville_adresse", length = 100)
  private String ville;

  @Column(name = "quartier_adresse", length = 100)
  private String quartier;

  @Column(name = "rue_adresse", length = 200)
  private String rue;

  @Column(name = "instructions_adresse", length = 1000)
  private String instructions;
}
