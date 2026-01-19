package malick.devweb.sett_back.dto.reponses;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "Réponse pour une option de service")
public class ReponseOptionService {

  @Schema(description = "ID de l'option", example = "1")
  private Long id;

  @Schema(description = "Identifiant unique", example = "lavage_complet")
  private String identifiant;

  @Schema(description = "Nom de l'option", example = "Lavage Complet")
  private String nom;

  @Schema(description = "Description", example = "Nettoyage complet avec lavage")
  private String description;

  @Schema(description = "Prix", example = "5000.0")
  private Double prix;

  @Schema(description = "Durée ajoutée en minutes", example = "30")
  private Integer dureeAjoutMinutes;

  @Schema(description = "Statut actif", example = "true")
  private Boolean estActif;

  @Schema(description = "Ordre d'affichage", example = "1")
  private Integer ordreAffichage;

  @Schema(description = "Icône", example = "fas fa-soap")
  private String icone;

  @Schema(description = "ID du service associé", example = "1")
  private Long serviceId;

  @Schema(description = "Nom du service associé", example = "Nettoyage Maison")
  private String serviceNom;

  @Schema(description = "Date de création")
  private LocalDateTime dateCreation;

  @Schema(description = "Date de modification")
  private LocalDateTime dateModification;
}
