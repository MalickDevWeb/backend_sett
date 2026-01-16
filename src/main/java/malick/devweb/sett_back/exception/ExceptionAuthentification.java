package malick.devweb.sett_back.exception;

public class ExceptionAuthentification extends RuntimeException {

  public ExceptionAuthentification(String message) {
    super(message);
  }

  public ExceptionAuthentification(String message, Throwable cause) {
    super(message, cause);
  }
}
