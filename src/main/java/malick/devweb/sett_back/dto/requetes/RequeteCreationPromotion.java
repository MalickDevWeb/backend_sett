package malick.devweb.sett_back.dto.requetes;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import malick.devweb.sett_back.entity.enums.TypeReduction;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequeteCreationPromotion {

  @NotBlank(message = "Le titre est obligatoire")
  @Size(min = 3, max = 100, message = "Le titre doit contenir entre 3 et 100 caractères")
  private String titre;

  @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères")
  private String description;

  @Size(min = 3, max = 50, message = "Le code promo doit contenir entre 3 et 50 caractères")
  @Pattern(regexp = "^[A-Z0-9_-]+$", message = "Le code promo ne peut contenir que des lettres majuscules, chiffres, tirets et underscores")
  private String codePromo;

  @DecimalMin(value = "0.0", message = "Le pourcentage ne peut pas être négatif")
  @DecimalMax(value = "100.0", message = "Le pourcentage ne peut pas dépasser 100%")
  private Double reductionPourcentage;

  @DecimalMin(value = "0.0", message = "La réduction fixe ne peut pas être négative")
  private Double reductionFixe;

  @NotNull(message = "Le type de réduction est obligatoire")
  private TypeReduction typeReduction = TypeReduction.POURCENTAGE;

  @NotNull(message = "La date de début est obligatoire")
  @Future(message = "La date de début doit être dans le futur")
  private LocalDateTime dateDebut;

  @Future(message = "La date de fin doit être dans le futur")
  private LocalDateTime dateFin;

  @Min(value = 1, message = "L'utilisation maximale doit être d'au moins 1")
  private Integer utilisationMaximale;

  private String categoriesCiblees; // JSON string
  private String servicesCibles; // JSON string
  private String clientsCibles; // JSON string

  @DecimalMin(value = "0.0", message = "Le montant minimum ne peut pas être négatif")
  private Double montantMinimum;

  @Pattern(regexp = "^https?://.*", message = "L'URL de l'image doit être valide")
  private String imageUrl;

  private String couleurFond;
  private Integer ordreAffichage;
}
