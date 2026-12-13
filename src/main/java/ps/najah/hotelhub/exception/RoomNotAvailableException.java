package ps.najah.hotelhub.exception;

/** The room is under maintenance or already booked for overlapping dates. */
public class RoomNotAvailableException extends HotelException {
    public RoomNotAvailableException(String message) {
        super(message);
    }
}
