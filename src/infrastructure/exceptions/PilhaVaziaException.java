package infrastructure.exceptions;

public class PilhaVaziaException extends RuntimeException {
    public PilhaVaziaException(String message) {
        super(message);
    }
}
