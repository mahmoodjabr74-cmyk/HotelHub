package ps.najah.hotelhub.command;

import ps.najah.hotelhub.service.CancellationService;

/** Cancels a booking. Undo is refused when a refund was already paid. */
public final class CancelBookingCommand implements Command {
    private final CancellationService cancellations;
    private final String bookingId;

    public CancelBookingCommand(CancellationService cancellations, String bookingId) {
        this.cancellations = cancellations;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        cancellations.cancel(bookingId);
    }

    @Override
    public void undo() {
        cancellations.undoCancel(bookingId);
    }

    @Override
    public String description() {
        return "Cancel " + bookingId;
    }
}
