package ps.najah.hotelhub.exception;

/** Undo or redo was requested but the history is empty. */
public class NothingToUndoException extends HotelException {
    public NothingToUndoException(String message) {
        super(message);
    }
}
