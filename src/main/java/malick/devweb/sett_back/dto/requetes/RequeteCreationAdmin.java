package malick.devweb.sett_back.dto.requetes;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequeteCreationAdmin {

  @NotBlank(message = "Le nom complet est obligatoire")
  @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
  private String nomComplet;

  @NotBlank(message = "L'email est obligatoire")
  @Email(message = "Format d'email invalide")
  private String email;

  @NotBlank(message = "Le numéro de téléphone est obligatoire")
  @Pattern(regexp = "^\\+221[76-8][0-9]{7}$", message = "Le numéro doit être au format +221XXXXXXXXX")
  private String numeroTelephone;

  @NotBlank(message = "Le mot de passe est obligatoire")
  @Size(min = 8, max = 100, message = "Le mot de passe doit contenir entre 8 et 100 caractères")
  @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]", message = "Le mot de passe doit contenir au moins une minuscule, une majuscule, un chiffre et un caractère spécial")
  private String motDePasse;

  private Boolean estSuperAdmin = false;
  private Boolean peutGererAgents = true;
  private Boolean peutGererClients = true;
  private Boolean peutGererReservations = true;
  private Boolean peutGererPaiements = true;
  private Boolean peutVoirStatistiques = true;
  private Boolean peutConfigurerSysteme = false;
}
