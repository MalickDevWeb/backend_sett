package malick.devweb.sett_back.dto.reponses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import malick.devweb.sett_back.entity.enums.GroupeParametreEnum;
import malick.devweb.sett_back.entity.enums.TypeParametreEnum;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReponseParametre {

  private UUID id;
  private String cle;
  private String valeur;
  private TypeParametreEnum type;
  private GroupeParametreEnum groupe;
  private String description;
  private Boolean estModifiable;
  private String valeurParDefaut;
  private String optionsPossibles;
  private LocalDateTime dateCreation;
  private LocalDateTime dateModification;
  private String modifiePar;

  // Constructeur simplifié
  public ReponseParametre(String cle, String valeur, TypeParametreEnum type, GroupeParametreEnum groupe,
      String description) {
    this.cle = cle;
    this.valeur = valeur;
    this.type = type;
    this.groupe = groupe;
    this.description = description;
    this.estModifiable = true;
  }
}
