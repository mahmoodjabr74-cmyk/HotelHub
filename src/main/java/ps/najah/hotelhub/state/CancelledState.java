package ps.najah.hotelhub.state;

import ps.najah.hotelhub.exception.UndoNotAllowedException;
import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.BookingStatus;
import ps.najah.hotelhub.model.Money;

/**
 * Cancelled. Remembers the state it came from so the cancellation can be undone,
 * unless money was already refunded to the guest.
 */
public final class CancelledState implements BookingState {
    private final BookingState previous;

    CancelledState(BookingState previous) {
        this.previous = previous;
    }

    @Override
    public BookingStatus status() {
        return BookingStatus.CANCELLED;
    }

    @Override
    public BookingState undoCancel(Booking booking) {
        booking.refund().filter(r -> r.moneyWasReturned()).ifPresent(r -> {
            throw new UndoNotAllowedException("Undo refused: a refund of " + r.amount() + " was already paid back to "
                    + booking.guest().name() + " through " + booking.payment().map(p -> p.provider().displayName())
                    .orElse("the provider") + ". A refunded cancellation cannot be undone because the money "
                    + "cannot be taken back automatically; create a new booking instead.");
        });
        return previous;
    }

    /** Money kept from a paid booking; the refund is subtracted separately in the report. */
    @Override
    public Money earnedRevenue(Booking booking) {
        return booking.payment().map(p -> booking.total()).orElse(Money.ZERO);
    }
}
