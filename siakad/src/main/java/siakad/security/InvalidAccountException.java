package siakad.security;

public final class InvalidAccountException extends IllegalStateException {
    public InvalidAccountException(String message) {
        super(message);
    }

    public InvalidAccountException(String message, Throwable cause) {
        super(message, cause);
    }
}
