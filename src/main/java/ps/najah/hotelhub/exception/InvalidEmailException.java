package ps.najah.hotelhub.exception;

/** An e-mail address does not have a valid format. */
public class InvalidEmailException extends HotelException {
    public InvalidEmailException(String message) {
        super(message);
    }
}
