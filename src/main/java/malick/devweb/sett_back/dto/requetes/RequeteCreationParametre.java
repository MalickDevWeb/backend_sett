package malick.devweb.sett_back.dto.requetes;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import malick.devweb.sett_back.entity.enums.GroupeParametreEnum;
import malick.devweb.sett_back.entity.enums.TypeParametreEnum;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequeteCreationParametre {

    @NotBlank(message = "La clé est obligatoire")
    @Size(min = 3, max = 100, message = "La clé doit contenir entre 3 et 100 caractères")
    @Pattern(regexp = "^[A-Z_][A-Z0-9_]*$", message = "La clé doit être en majuscules avec underscores uniquement")
    private String cle;

    @NotBlank(message = "La valeur est obligatoire")
    private String valeur;

    @NotNull(message = "Le type est obligatoire")
    private TypeParametreEnum type;

    @NotNull(message = "Le groupe est obligatoire")
    private GroupeParametreEnum groupe;

    @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères")
    private String description;

    private Boolean estModifiable = true;
    private String valeurParDefaut;
    private String optionsPossibles; // JSON string
}
