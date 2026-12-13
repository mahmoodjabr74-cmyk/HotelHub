package ps.najah.hotelhub.state;

import ps.najah.hotelhub.exception.InvalidStateTransitionException;
import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.BookingStatus;
import ps.najah.hotelhub.model.Money;

import java.time.LocalDate;

/** Paid. Check-in is allowed on the check-in date only; may be cancelled (refund rules) or marked no-show. */
public final class ConfirmedState implements BookingState {
    public static final ConfirmedState INSTANCE = new ConfirmedState();

    private ConfirmedState() {
    }

    @Override
    public BookingStatus status() {
        return BookingStatus.CONFIRMED;
    }

    @Override
    public BookingState checkIn(Booking booking, LocalDate today) {
        LocalDate checkInDate = booking.stay().checkIn();
        if (!today.equals(checkInDate)) {
            throw new InvalidStateTransitionException("Check-in for booking " + booking.id()
                    + " is only possible on " + checkInDate + " (today is " + today + ").");
        }
        return CheckedInState.INSTANCE;
    }

    @Override
    public BookingState cancel(Booking booking) {
        return new CancelledState(this);
    }

    @Override
    public BookingState markNoShow(Booking booking, LocalDate today) {
        if (today.isBefore(booking.stay().checkIn())) {
            throw new InvalidStateTransitionException("A no-show can only be recorded on or after "
                    + booking.stay().checkIn() + ".");
        }
        return NoShowState.INSTANCE;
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
