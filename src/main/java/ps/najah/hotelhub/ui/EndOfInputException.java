package ps.najah.hotelhub.ui;

/** Thrown when standard input is closed, so the menus can exit cleanly. */
public final class EndOfInputException extends RuntimeException {
    public EndOfInputException() {
        super("Input closed");
    }
}
