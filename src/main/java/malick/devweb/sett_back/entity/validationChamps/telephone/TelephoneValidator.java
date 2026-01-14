package malick.devweb.sett_back.entity.validationChamps.telephone;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TelephoneValidator  implements ConstraintValidator <TelephoneSenegal, String>{

  @Override
  public boolean isValid(String value ,ConstraintValidatorContext context){
    if (value == null ) return false;
    return value.matches("^\\+221[0-9]{9}$");

  }

}
