package ps.najah.hotelhub.ui;

import ps.najah.hotelhub.app.HotelSystem;
import ps.najah.hotelhub.command.CancelBookingCommand;
import ps.najah.hotelhub.command.CheckInCommand;
import ps.najah.hotelhub.command.CheckOutCommand;
import ps.najah.hotelhub.command.Command;
import ps.najah.hotelhub.command.CreateBookingCommand;
import ps.najah.hotelhub.exception.PaymentDeclinedException;
import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.BookingRequest;
import ps.najah.hotelhub.model.Extra;
import ps.najah.hotelhub.model.MembershipLevel;
import ps.najah.hotelhub.model.PaymentReceipt;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;

/** Receptionist role: guests, bookings, payments, check-in/out, cancellations, undo/redo. */
public final class ReceptionistMenu extends ConsoleMenu {
    private static final Map<String, Extra> EXTRA_KEYS = Map.of(
            "1", Extra.EXTRA_BED, "2", Extra.AIRPORT_PICKUP, "3", Extra.LATE_CHECKOUT);

    private final HotelSystem system;

    public ReceptionistMenu(ConsoleIO io, HotelSystem system) {
        super(io, "Receptionist");
        this.system = system;
        option("1", "Register guest", this::registerGuest);
        option("2", "List guests", () -> system.guests().all().forEach(g -> io.println("  " + g)));
        option("3", "List rooms", () -> system.rooms().all().forEach(r -> io.println("  " + r)));
        option("4", "New booking", this::newBooking);
        option("5", "Pay booking", this::pay);
        option("6", "Check in", () -> runCommand(new CheckInCommand(system.stays(), bookingId())));
        option("7", "Check out", () -> runCommand(new CheckOutCommand(system.stays(), bookingId())));
        option("8", "Cancel booking", this::cancel);
        option("9", "Mark no-show", () -> io.success(system.stays().markNoShow(bookingId()).toString()));
        option("10", "List bookings", () -> system.bookings().all().forEach(b -> io.println("  " + b)));
        option("11", "Booking details", this::details);
        option("12", "Undo", () -> io.success("Undone: " + system.history().undo().description()));
        option("13", "Redo", () -> io.success("Redone: " + system.history().redo().description()));
        option("14", "Show undo/redo history", this::history);
    }

    private void registerGuest() {
        String name = io.line("Name: ");
        String email = io.line("Email: ");
        String phone = io.line("Phone (empty = none): ");
        String level = io.line("Membership REGULAR/SILVER/GOLD [REGULAR]: ");
        MembershipLevel membership = level.isBlank() ? MembershipLevel.REGULAR
                : MembershipLevel.valueOf(level.trim().toUpperCase(Locale.ROOT));
        io.success("Registered " + system.guests().register(name, email, phone, membership));
    }

    private void newBooking() {
        BookingRequest.Builder builder = BookingRequest.builder()
                .guest(system.guests().find(io.line("Guest id (e.g. G-1): ")))
                .room(io.integer("Room number: "))
                .checkIn(io.date("Check-in"))
                .checkOut(io.date("Check-out"));
        String extras = io.line("Extras (1=extra bed, 2=airport pickup, 3=late checkout, e.g. 1,3; empty = none): ");
        Arrays.stream(extras.split(","))
                .map(String::trim)
                .filter(key -> !key.isEmpty())
                .forEach(key -> builder.extra(extraFor(key)));
        builder.specialRequests(io.line("Special requests (optional): "));
        CreateBookingCommand command = new CreateBookingCommand(system.bookings(), builder.build());
        system.history().execute(command);
        Booking booking = command.createdBooking();
        io.success("Created " + booking);
        io.println("  Price: " + booking.price().breakdown() + " = subtotal " + booking.price().subtotal()
                + " -> " + booking.price().policyName() + " policy + VAT = " + booking.total());
    }

    private Extra extraFor(String key) {
        Extra extra = EXTRA_KEYS.get(key);
        if (extra == null) {
            throw new IllegalArgumentException("Unknown extra \"" + key + "\".");
        }
        return extra;
    }

    private void pay() {
        String id = bookingId();
        try {
            PaymentReceipt receipt = system.payments().pay(id);
            io.success("Paid " + receipt.amount() + " via " + receipt.provider().displayName()
                    + " (transaction " + receipt.transactionId() + "). Booking is CONFIRMED.");
        } catch (PaymentDeclinedException declined) {
            io.error(declined.getMessage() + ". Booking " + id + " stays PENDING.");
        }
    }

    private void cancel() {
        String id = bookingId();
        runCommand(new CancelBookingCommand(system.cancellations(), id));
        Booking booking = system.bookings().find(id);
        io.println("  " + booking.refund()
                .map(r -> "Refund: " + r.amount() + " (" + r.policyName() + ")")
                .orElse("No refund needed (booking was not paid)."));
    }

    private void details() {
        Booking booking = system.bookings().find(bookingId());
        io.println("  " + booking);
        io.println("  Guest: " + booking.guest());
        io.println("  Extras: " + booking.extras() + " | Special requests: "
                + (booking.specialRequests().isEmpty() ? "-" : booking.specialRequests()));
        io.println("  Price: " + booking.price().breakdown() + " | policy " + booking.price().policyName()
                + " | total " + booking.total());
        io.println("  Payment: " + booking.payment().map(Object::toString).orElse("none"));
        io.println("  Refund: " + booking.refund().map(Object::toString).orElse("none"));
    }

    private void history() {
        io.println("  Undo stack (latest first): " + system.history().undoList());
        io.println("  Redo stack (latest first): " + system.history().redoList());
    }

    private void runCommand(Command command) {
        system.history().execute(command);
        io.success(command.description());
    }

    private String bookingId() {
        return io.line("Booking id (e.g. BK-1001): ").toUpperCase(Locale.ROOT);
    }
}
