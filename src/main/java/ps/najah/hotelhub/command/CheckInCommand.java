package ps.najah.hotelhub.command;

import ps.najah.hotelhub.service.StayService;

/** Checks a guest in. Undo: booking back to CONFIRMED, room back to AVAILABLE. */
public final class CheckInCommand implements Command {
    private final StayService stays;
    private final String bookingId;

    public CheckInCommand(StayService stays, String bookingId) {
        this.stays = stays;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        stays.checkIn(bookingId);
    }

    @Override
    public void undo() {
        stays.undoCheckIn(bookingId);
    }

    @Override
    public String description() {
        return "Check in " + bookingId;
    }
}
