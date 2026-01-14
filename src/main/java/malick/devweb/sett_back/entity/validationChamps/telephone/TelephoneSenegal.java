package malick.devweb.sett_back.entity.validationChamps.telephone;

import jakarta.validation.Payload;

public @interface TelephoneSenegal {

  String message() default "Numero de Telephon Invalid.";
  Class<?>[] groups() default {};
  Class<? extends Payload>[] payload() default {};


}
