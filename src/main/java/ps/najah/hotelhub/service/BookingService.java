package ps.najah.hotelhub.service;

import ps.najah.hotelhub.event.BookingEventPublisher;
import ps.najah.hotelhub.event.BookingEventType;
import ps.najah.hotelhub.exception.InvalidBookingException;
import ps.najah.hotelhub.exception.NotFoundException;
import ps.najah.hotelhub.exception.RoomNotAvailableException;
import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.BookingRequest;
import ps.najah.hotelhub.model.DateRange;
import ps.najah.hotelhub.model.PriceQuote;
import ps.najah.hotelhub.model.Room;
import ps.najah.hotelhub.pricing.PricingService;
import ps.najah.hotelhub.repository.BookingRepository;
import ps.najah.hotelhub.repository.RoomRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Creates bookings: checks the room, prevents double-booking, freezes the price. */
public final class BookingService {
    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final PricingService pricing;
    private final EventFactory events;
    private final Clock clock;
    private final IdSequence ids = new IdSequence("BK-", 1001);

    public BookingService(BookingRepository bookings, RoomRepository rooms, PricingService pricing,
                          BookingEventPublisher publisher, Clock clock) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.pricing = pricing;
        this.events = new EventFactory(publisher, clock);
        this.clock = clock;
    }

    public Booking create(BookingRequest request) {
        Room room = rooms.findByNumber(request.roomNumber())
                .orElseThrow(() -> new NotFoundException("No room number " + request.roomNumber()));
        room.ensureBookable();
        LocalDate today = LocalDate.now(clock);
        if (request.stay().checkIn().isBefore(today)) {
            throw new InvalidBookingException("Check-in " + request.stay().checkIn() + " is in the past (today is " + today + ").");
        }
        ensureFree(room, request.stay(), "");
        PriceQuote quote = pricing.quote(room, request.stay(), request.extras(), request.guest().membership());
        Booking booking = new Booking(ids.next(), request, room, quote);
        bookings.save(booking);
        events.publish(BookingEventType.CREATED, booking, "total " + quote.total() + " (" + quote.policyName() + ")");
        return booking;
    }

    /** Undo of "create booking": only an unpaid PENDING booking may disappear. */
    public void remove(String bookingId) {
        Booking booking = find(bookingId);
        booking.ensureRemovable();
        bookings.delete(bookingId);
    }

    /** Redo of "create booking": puts the same booking (same id and price) back if the room is still free. */
    public void restore(Booking booking) {
        booking.room().ensureBookable();
        ensureFree(booking.room(), booking.stay(), booking.id());
        bookings.save(booking);
        events.publish(BookingEventType.CREATED, booking, "restored by redo");
    }

    public Booking find(String bookingId) {
        return bookings.findById(bookingId).orElseThrow(() -> new NotFoundException("No booking with id " + bookingId));
    }

    public List<Booking> all() {
        return bookings.findAll();
    }

    private void ensureFree(Room room, DateRange stay, String ignoredBookingId) {
        bookings.findByRoom(room.number()).stream()
                .filter(Booking::reservesRoom)
                .filter(other -> !other.id().equals(ignoredBookingId))
                .filter(other -> other.stay().overlaps(stay))
                .findFirst()
                .ifPresent(other -> {
                    throw new RoomNotAvailableException("Room " + room.number() + " is not available for " + stay
                            + ": already booked " + other.stay() + " (" + other.id() + ").");
                });
    }
}
