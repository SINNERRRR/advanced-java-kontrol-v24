public class InvalidAddressException extends AppException{
    public InvalidAddressException(String message) {
        super(message);
    }
    public InvalidAddressException(String message, Throwable cause) {
        super(message, cause);
    }
}
