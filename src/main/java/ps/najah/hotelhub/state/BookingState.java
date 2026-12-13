package ps.najah.hotelhub.state;

import ps.najah.hotelhub.exception.InvalidStateTransitionException;
import ps.najah.hotelhub.exception.UndoNotAllowedException;
import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.BookingStatus;
import ps.najah.hotelhub.model.Money;

import java.time.LocalDate;

/**
 * State pattern: one implementation per booking status. By default every action is refused;
 * a state overrides only the actions it allows and returns the next state.
 */
public interface BookingState {

    BookingStatus status();

    default BookingState confirmPayment(Booking booking) {
        throw refuse("pay for");
    }

    default BookingState checkIn(Booking booking, LocalDate today) {
        throw refuse("check in");
    }

    default BookingState checkOut(Booking booking) {
        throw refuse("check out");
    }

    default BookingState cancel(Booking booking) {
        throw refuse("cancel");
    }

    default BookingState markNoShow(Booking booking, LocalDate today) {
        throw refuse("mark as no-show");
    }

    default BookingState undoCheckIn(Booking booking) {
        throw new UndoNotAllowedException("Cannot undo a check-in: booking is " + status() + ".");
    }

    default BookingState undoCheckOut(Booking booking) {
        throw new UndoNotAllowedException("Cannot undo a check-out: booking is " + status() + ".");
    }

    default BookingState undoCancel(Booking booking) {
        throw new UndoNotAllowedException("Cannot undo a cancellation: booking is " + status() + ".");
    }

    default void ensureRemovable(Booking booking) {
        throw new UndoNotAllowedException("Booking " + booking.id() + " is " + status()
                + "; only an unpaid PENDING booking can be removed.");
    }

    /** True while the booking blocks its room for its dates. */
    default boolean reservesRoom() {
        return false;
    }

    /** True when the booking's nights count as booked room-nights in reports. */
    default boolean occupiesRoomNights() {
        return false;
    }

    default Money earnedRevenue(Booking booking) {
        return Money.ZERO;
    }

    private InvalidStateTransitionException refuse(String action) {
        return new InvalidStateTransitionException("Invalid state transition: cannot " + action
                + " a booking that is " + status() + ".");
    }
}
