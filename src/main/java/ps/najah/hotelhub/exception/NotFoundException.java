package ps.najah.hotelhub.exception;

/** A guest, room, booking or task with the given id does not exist. */
public class NotFoundException extends HotelException {
    public NotFoundException(String message) {
        super(message);
    }
}
