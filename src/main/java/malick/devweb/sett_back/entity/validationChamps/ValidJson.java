package malick.devweb.sett_back.entity.validationChamps;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = JsonValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidJson {
    String message() default "Format JSON invalide";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
