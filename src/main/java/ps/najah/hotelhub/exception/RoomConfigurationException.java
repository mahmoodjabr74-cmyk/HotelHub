package ps.najah.hotelhub.exception;

/** rooms.txt is missing or contains an invalid line. */
public class RoomConfigurationException extends HotelException {
    public RoomConfigurationException(String message) {
        super(message);
    }

    public RoomConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
