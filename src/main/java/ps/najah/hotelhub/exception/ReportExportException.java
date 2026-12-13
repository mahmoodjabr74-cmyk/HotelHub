package ps.najah.hotelhub.exception;

/** A monthly report could not be written to disk. */
public class ReportExportException extends HotelException {
    public ReportExportException(String message, Throwable cause) {
        super(message, cause);
    }
}
