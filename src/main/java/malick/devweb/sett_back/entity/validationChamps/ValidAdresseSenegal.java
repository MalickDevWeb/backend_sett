package malick.devweb.sett_back.entity.validationChamps;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = AdresseSenegalValidator.class)
@Target({ ElementType.TYPE, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidAdresseSenegal {
    String message() default "Adresse invalide pour le Sénégal";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
