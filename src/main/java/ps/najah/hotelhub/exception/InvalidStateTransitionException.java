package ps.najah.hotelhub.exception;

/** The requested action is not allowed in the current booking or room state. */
public class InvalidStateTransitionException extends HotelException {
    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
