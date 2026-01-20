package malick.devweb.sett_back.dto.reponses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import malick.devweb.sett_back.entity.enums.TypeReduction;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReponsePromotion {

  private Long id;
  private String titre;
  private String description;
  private String codePromo;
  private Double reductionPourcentage;
  private Double reductionFixe;
  private TypeReduction typeReduction;
  private LocalDateTime dateDebut;
  private LocalDateTime dateFin;
  private Boolean estActif;
  private Integer utilisationMaximale;
  private Integer utilisationActuelle;
  private String categoriesCiblees;
  private String servicesCibles;
  private Double montantMinimum;
  private String imageUrl;
  private Integer ordreAffichage;
  private LocalDateTime dateCreation;
  private String createurId;

  // Constructeur simplifié pour liste
  public ReponsePromotion(Long id, String titre, String codePromo, Double reductionPourcentage,
      LocalDateTime dateDebut, LocalDateTime dateFin, Boolean estActif) {
    this.id = id;
    this.titre = titre;
    this.codePromo = codePromo;
    this.reductionPourcentage = reductionPourcentage;
    this.dateDebut = dateDebut;
    this.dateFin = dateFin;
    this.estActif = estActif;
  }
}
