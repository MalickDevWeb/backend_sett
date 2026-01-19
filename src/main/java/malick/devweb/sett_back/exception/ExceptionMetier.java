package malick.devweb.sett_back.exception;

public class ExceptionMetier extends RuntimeException {

    public ExceptionMetier(String message) {
        super(message);
    }

    public ExceptionMetier(String message, Throwable cause) {
        super(message, cause);
    }
}
