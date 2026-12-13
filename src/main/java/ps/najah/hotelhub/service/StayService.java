package ps.najah.hotelhub.service;

import ps.najah.hotelhub.event.BookingEventPublisher;
import ps.najah.hotelhub.event.BookingEventType;
import ps.najah.hotelhub.exception.NotFoundException;
import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.repository.BookingRepository;

import java.time.Clock;
import java.time.LocalDate;

/** Check-in, check-out and no-show, plus the undo operations used by the commands. */
public final class StayService {
    private final BookingRepository bookings;
    private final HousekeepingService housekeeping;
    private final EventFactory events;
    private final Clock clock;

    public StayService(BookingRepository bookings, HousekeepingService housekeeping,
                       BookingEventPublisher publisher, Clock clock) {
        this.bookings = bookings;
        this.housekeeping = housekeeping;
        this.events = new EventFactory(publisher, clock);
        this.clock = clock;
    }

    public Booking checkIn(String bookingId) {
        Booking booking = find(bookingId);
        booking.checkIn(LocalDate.now(clock));
        events.publish(BookingEventType.CHECKED_IN, booking, "");
        return booking;
    }

    /** Room becomes DIRTY; the housekeeping listener reacts to the CHECKED_OUT event and creates a task. */
    public Booking checkOut(String bookingId) {
        Booking booking = find(bookingId);
        booking.checkOut();
        events.publish(BookingEventType.CHECKED_OUT, booking, "");
        return booking;
    }

    public Booking markNoShow(String bookingId) {
        Booking booking = find(bookingId);
        booking.markNoShow(LocalDate.now(clock));
        events.publish(BookingEventType.NO_SHOW, booking, "no refund");
        return booking;
    }

    public Booking undoCheckIn(String bookingId) {
        Booking booking = find(bookingId);
        booking.undoCheckIn();
        return booking;
    }

    /** Booking back to CHECKED_IN, room back to OCCUPIED, the open housekeeping task is removed. */
    public Booking undoCheckOut(String bookingId) {
        Booking booking = find(bookingId);
        booking.undoCheckOut();
        housekeeping.removeOpenTaskFor(bookingId);
        return booking;
    }

    private Booking find(String bookingId) {
        return bookings.findById(bookingId).orElseThrow(() -> new NotFoundException("No booking with id " + bookingId));
    }
}
