package ps.najah.hotelhub.exception;

/** An undo would break a business rule, for example a refund that was already paid. */
public class UndoNotAllowedException extends HotelException {
    public UndoNotAllowedException(String message) {
        super(message);
    }
}
