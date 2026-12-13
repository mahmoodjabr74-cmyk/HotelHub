package ps.najah.hotelhub.state;

import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.BookingStatus;
import ps.najah.hotelhub.model.Money;

/** Stay finished. Final, except that the receptionist may undo the check-out. */
public final class CheckedOutState implements BookingState {
    public static final CheckedOutState INSTANCE = new CheckedOutState();

    private CheckedOutState() {
    }

    @Override
    public BookingStatus status() {
        return BookingStatus.CHECKED_OUT;
    }

    @Override
    public BookingState undoCheckOut(Booking booking) {
        return CheckedInState.INSTANCE;
    }

    @Override
    public boolean occupiesRoomNights() {
        return true;
    }

    @Override
    public Money earnedRevenue(Booking booking) {
        return booking.total();
    }
}
