package ps.najah.hotelhub.state;

import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.BookingStatus;
import ps.najah.hotelhub.model.Money;

/** The guest never arrived. Final; no refund is given, so the payment is kept. */
public final class NoShowState implements BookingState {
    public static final NoShowState INSTANCE = new NoShowState();

    private NoShowState() {
    }

    @Override
    public BookingStatus status() {
        return BookingStatus.NO_SHOW;
    }

    @Override
    public Money earnedRevenue(Booking booking) {
        return booking.total();
    }
}
