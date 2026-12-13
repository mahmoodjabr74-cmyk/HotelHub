package ps.najah.hotelhub.command;

import ps.najah.hotelhub.service.StayService;

/** Checks a guest out. Undo: CHECKED_IN, room OCCUPIED, housekeeping task removed. */
public final class CheckOutCommand implements Command {
    private final StayService stays;
    private final String bookingId;

    public CheckOutCommand(StayService stays, String bookingId) {
        this.stays = stays;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        stays.checkOut(bookingId);
    }

    @Override
    public void undo() {
        stays.undoCheckOut(bookingId);
    }

    @Override
    public String description() {
        return "Check out " + bookingId;
    }
}
