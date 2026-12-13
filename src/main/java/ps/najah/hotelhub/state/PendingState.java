package ps.najah.hotelhub.state;

import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.BookingStatus;

/** Created, not paid yet. Can be paid or cancelled (nothing to refund). */
public final class PendingState implements BookingState {
    public static final PendingState INSTANCE = new PendingState();

    private PendingState() {
    }

    @Override
    public BookingStatus status() {
        return BookingStatus.PENDING;
    }

    @Override
    public BookingState confirmPayment(Booking booking) {
        return ConfirmedState.INSTANCE;
    }

    @Override
    public BookingState cancel(Booking booking) {
        return new CancelledState(this);
    }

    @Override
    public void ensureRemovable(Booking booking) {
        // an unpaid pending booking may be removed (undo of "create booking")
    }

    @Override
    public boolean reservesRoom() {
        return true;
    }
}
