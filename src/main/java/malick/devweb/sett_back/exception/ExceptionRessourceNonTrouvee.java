package malick.devweb.sett_back.exception;

public class ExceptionRessourceNonTrouvee extends RuntimeException {

  public ExceptionRessourceNonTrouvee(String message) {
    super(message);
  }

  public ExceptionRessourceNonTrouvee(String message, Throwable cause) {
    super(message, cause);
  }
}
