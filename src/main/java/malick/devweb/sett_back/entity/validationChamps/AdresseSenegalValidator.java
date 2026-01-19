package malick.devweb.sett_back.entity.validationChamps;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import malick.devweb.sett_back.dto.requetes.RequeteAjoutAdresse;
import malick.devweb.sett_back.service.ServiceValidationGeographique;
import org.springframework.beans.factory.annotation.Autowired;

public class AdresseSenegalValidator implements ConstraintValidator<ValidAdresseSenegal, RequeteAjoutAdresse> {

    @Autowired
    private ServiceValidationGeographique validationGeographique;

    @Override
    public boolean isValid(RequeteAjoutAdresse adresse, ConstraintValidatorContext context) {
        if (adresse == null) {
            return true;
        }

        boolean isValid = true;
        context.disableDefaultConstraintViolation();

        // Valider les coordonnées GPS
        if (!validationGeographique.validerCoordonneesSenegal(adresse.getLatitude(), adresse.getLongitude())) {
            context.buildConstraintViolationWithTemplate(
                "Les coordonnées GPS ne correspondent pas au territoire sénégalais")
                .addPropertyNode("latitude")
                .addConstraintViolation();
            isValid = false;
        }

        // Valider la ville
        if (!validationGeographique.validerVilleSenegal(adresse.getVille())) {
            context.buildConstraintViolationWithTemplate(
                "La ville spécifiée n'existe pas au Sénégal")
                .addPropertyNode("ville")
                .addConstraintViolation();
            isValid = false;
        }

        // Valider le quartier dans la ville
        if (!validationGeographique.validerQuartierDansVille(adresse.getQuartier(), adresse.getVille())) {
            context.buildConstraintViolationWithTemplate(
                "Le quartier spécifié n'existe pas dans la ville indiquée")
                .addPropertyNode("quartier")
                .addConstraintViolation();
            isValid = false;
        }

        return isValid;
    }
}
