package ps.najah.hotelhub.command;

import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.BookingRequest;
import ps.najah.hotelhub.service.BookingService;

/** Creates a booking. Undo removes it (only while unpaid); redo puts the same booking back. */
public final class CreateBookingCommand implements Command {
    private final BookingService bookings;
    private final BookingRequest request;
    private Booking created;

    public CreateBookingCommand(BookingService bookings, BookingRequest request) {
        this.bookings = bookings;
        this.request = request;
    }

    @Override
    public void execute() {
        if (created == null) {
            created = bookings.create(request);
        } else {
            bookings.restore(created);
        }
    }

    @Override
    public void undo() {
        bookings.remove(created.id());
    }

    @Override
    public String description() {
        return "Create booking " + (created == null ? "" : created.id() + " ") + "for "
                + request.guest().name() + ", room " + request.roomNumber() + ", " + request.stay();
    }

    public Booking createdBooking() {
        return created;
    }
}
