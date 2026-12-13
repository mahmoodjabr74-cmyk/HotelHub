package ps.najah.hotelhub.state;

import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.BookingStatus;
import ps.najah.hotelhub.model.Money;

/** Guest is in the room. Can check out; the check-in can be undone. */
public final class CheckedInState implements BookingState {
    public static final CheckedInState INSTANCE = new CheckedInState();

    private CheckedInState() {
    }

    @Override
    public BookingStatus status() {
        return BookingStatus.CHECKED_IN;
    }

    @Override
    public BookingState checkOut(Booking booking) {
        return CheckedOutState.INSTANCE;
    }

    @Override
    public BookingState undoCheckIn(Booking booking) {
        return ConfirmedState.INSTANCE;
    }

    @Override
    public boolean reservesRoom() {
        return true;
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
