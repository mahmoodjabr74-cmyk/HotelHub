package ps.najah.hotelhub.acceptance;

import ps.najah.hotelhub.app.HotelSystemFactory;
import ps.najah.hotelhub.command.CancelBookingCommand;
import ps.najah.hotelhub.command.CheckInCommand;
import ps.najah.hotelhub.command.CheckOutCommand;
import ps.najah.hotelhub.command.CreateBookingCommand;
import ps.najah.hotelhub.exception.HotelException;
import ps.najah.hotelhub.exception.InvalidEmailException;
import ps.najah.hotelhub.exception.InvalidStateTransitionException;
import ps.najah.hotelhub.exception.PaymentDeclinedException;
import ps.najah.hotelhub.exception.RoomNotAvailableException;
import ps.najah.hotelhub.exception.UndoNotAllowedException;
import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.BookingStatus;
import ps.najah.hotelhub.model.Extra;
import ps.najah.hotelhub.model.Guest;
import ps.najah.hotelhub.model.HousekeepingTask;
import ps.najah.hotelhub.model.MembershipLevel;
import ps.najah.hotelhub.model.PaymentProvider;
import ps.najah.hotelhub.model.RoomStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Every scenario of Appendix A. Each one runs in its own fresh hotel. The appendix gives no year,
 * so all dates use 2027 and "today" is set explicitly (1 January 2027 unless the scenario needs another day).
 */
final class AcceptanceScenarios {
    private static final int YEAR = 2027;
    private static final LocalDate NEW_YEAR = date(1, 1);

    private final HotelSystemFactory factory;
    private final List<ScenarioResult> results = new ArrayList<>();

    AcceptanceScenarios(HotelSystemFactory factory) {
        this.factory = factory;
    }

    List<ScenarioResult> runAll() {
        results.clear();
        pricing();
        payments();
        refunds();
        roomsAndLifecycle();
        undo();
        return List.copyOf(results);
    }

    // ---------------- Pricing ----------------

    private void pricing() {
        check("P1", "REGULAR, Single, 3 nights, 10 Mar, no extras", "174.00", () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
            return h.book(h.guest(MembershipLevel.REGULAR), 101, date(3, 10), date(3, 13)).total().toString();
        });
        check("P2", "SILVER, Double, 2 nights, 5 Nov, extra bed", "231.42", () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
            return p2(h).total().toString();
        });
        check("P3", "GOLD, Suite, 8 nights, 1 Jul, pickup + late checkout", "1702.56", () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
            return p3(h).total().toString();
        });
        check("P4", "Ramadan Offer; REGULAR, Double, 3 nights, 15 Feb", "266.22", () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
            h.usePolicy("Ramadan Offer");
            return h.book(h.guest(MembershipLevel.REGULAR), 201, date(2, 15), date(2, 18)).total().toString();
        });
        results.add(run("P5", "P2 under Standard, then switch to Ramadan; check P2 again", "231.42 (unchanged)", () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
            Booking p2 = p2(h);
            h.usePolicy("Ramadan Offer");
            String after = p2.total().toString();
            return outcome(after + " (unchanged; active policy now " + h.system.pricing().current().name() + ")",
                    after.equals("231.42") && p2.price().policyName().equals("Standard"));
        }));
    }

    // ---------------- Payments ----------------

    private void payments() {
        results.add(run("Y1", "Pay booking P1 with PayFast", "Payment succeeds; booking CONFIRMED", () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
            Booking p1 = p1(h);
            h.system.payments().pay(p1.id());
            return outcome("Paid via PayFast; booking " + p1.status(), p1.status() == BookingStatus.CONFIRMED);
        }));
        results.add(run("Y2", "REGULAR, Suite, 20 nights, 1 Nov (3784.50); pay with GlobalPay",
                "Declined (over GlobalPay limit); stays PENDING; clear message", () -> {
                    ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.GLOBALPAY);
                    Booking y2 = y2(h);
                    String message = declineMessage(h, y2);
                    return outcome("total " + y2.total() + "; \"" + message + "\"; booking " + y2.status(),
                            y2.total().toString().equals("3784.50") && message.contains("GlobalPay limit")
                                    && y2.status() == BookingStatus.PENDING);
                }));
        results.add(run("Y3", "Manager switches to PayFast; pay the Y2 booking again", "Payment succeeds; booking CONFIRMED", () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.GLOBALPAY);
            Booking y2 = y2(h);
            declineMessage(h, y2);
            h.system.paymentProviders().switchTo(PaymentProvider.PAYFAST);
            h.system.payments().pay(y2.id());
            return outcome("Paid via " + y2.payment().orElseThrow().provider().displayName() + "; booking " + y2.status(),
                    y2.status() == BookingStatus.CONFIRMED);
        }));
    }

    // ---------------- Cancellations and refunds ----------------

    private void refunds() {
        refundCheck("R1", "P1 cancelled on 1 March (9 days before)", date(3, 1), "174.00 (100%)");
        refundCheck("R2", "P1 cancelled on 6 March (4 days before)", date(3, 6), "87.00 (50%)");
        refundCheck("R3", "P1 cancelled on 9 March (1 day before)", date(3, 9), "0.00 (0%)");
        check("R4", "P3 (GOLD) cancelled 1 day before check-in", "1702.56 (100%)", () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
            Booking p3 = p3(h);
            h.system.payments().pay(p3.id());
            h.today(date(6, 30));
            h.system.cancellations().cancel(p3.id());
            return refundText(p3);
        });
        results.add(run("R5", "Cancel a PENDING (unpaid) booking", "Cancelled; no refund needed", () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
            Booking p1 = p1(h);
            h.system.cancellations().cancel(p1.id());
            return outcome(p1.status() + "; " + p1.refund().map(r -> "refund " + r.amount()).orElse("no refund needed"),
                    p1.status() == BookingStatus.CANCELLED && p1.refund().isEmpty());
        }));
    }

    private void refundCheck(String id, String scenario, LocalDate cancelOn, String expected) {
        check(id, scenario, expected, () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
            Booking p1 = p1(h);
            h.system.payments().pay(p1.id());
            h.today(cancelOn);
            h.system.cancellations().cancel(p1.id());
            return refundText(p1);
        });
    }

    // ---------------- Rooms, lifecycle ----------------

    private void roomsAndLifecycle() {
        results.add(run("L1", "Room 201 booked 10-13 Mar; new booking 12-14 Mar", "Rejected: room not available", () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
            h.book(h.guest(MembershipLevel.REGULAR), 201, date(3, 10), date(3, 13));
            return expectFailure(RoomNotAvailableException.class,
                    () -> h.book(h.guest(MembershipLevel.REGULAR), 201, date(3, 12), date(3, 14)));
        }));
        results.add(run("L2", "Room 201 booked 10-13 Mar; new booking 13-15 Mar", "Accepted", () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
            h.book(h.guest(MembershipLevel.REGULAR), 201, date(3, 10), date(3, 13));
            Booking second = h.book(h.guest(MembershipLevel.REGULAR), 201, date(3, 13), date(3, 15));
            return outcome("Accepted: " + second.id() + " " + second.stay() + " (" + second.status() + ")", true);
        }));
        results.add(run("L3", "Book room 302 (MAINTENANCE in rooms.txt)", "Rejected with a clear message", () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
            return expectFailure(RoomNotAvailableException.class,
                    () -> h.book(h.guest(MembershipLevel.REGULAR), 302, date(3, 10), date(3, 13)));
        }));
        results.add(run("L4", "Check in a PENDING booking", "Rejected: invalid state transition", () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
            Booking p1 = p1(h);
            h.today(date(3, 10));
            return expectFailure(InvalidStateTransitionException.class, () -> h.system.stays().checkIn(p1.id()));
        }));
        results.add(run("L5", "Full flow: book -> pay -> check in -> check out",
                "CHECKED_OUT; room DIRTY; task created; notified each step; all audited", () -> {
                    FullFlow f = fullFlow();
                    Booking b = f.booking;
                    String email = b.guest().email().value();
                    String phone = b.guest().phone().orElseThrow().value();
                    long emails = f.hotel.system.sentEmails().countSentTo(email);
                    long sms = f.hotel.system.sentSms().countSentTo(phone);
                    long auditedEvents = f.hotel.system.auditLog().entries().stream()
                            .filter(e -> e.category().equals("BOOKING") && e.message().contains(b.id())).count();
                    boolean task = f.hotel.system.housekeeping().hasOpenTaskFor(b.id());
                    return outcome(b.status() + "; room " + b.room().status() + "; task=" + task + "; emails=" + emails
                                    + ", sms=" + sms + "; audited events=" + auditedEvents,
                            b.status() == BookingStatus.CHECKED_OUT && b.room().status() == RoomStatus.DIRTY && task
                                    && emails == 4 && sms == 4 && auditedEvents == 4);
                }));
        results.add(run("L6", "Housekeeping marks the room from L5 as cleaned", "Room AVAILABLE; task completed", () -> {
            FullFlow f = fullFlow();
            HousekeepingTask task = f.hotel.system.housekeeping().openTasks().get(0);
            f.hotel.system.housekeeping().markCleaned(task.id());
            return outcome("room " + f.booking.room().status() + "; task " + task.id() + " completed=" + task.isCompleted(),
                    f.booking.room().status() == RoomStatus.AVAILABLE && task.isCompleted());
        }));
        results.add(run("L7", "Guest without a phone number confirms a booking", "Email sent; no SMS sent", () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
            Guest guest = h.guestWithoutPhone(MembershipLevel.REGULAR);
            Booking booking = h.book(guest, 101, date(3, 10), date(3, 13));
            h.system.payments().pay(booking.id());
            long emails = h.system.sentEmails().countSentTo(guest.email().value());
            long sms = h.system.sentSms().totalSent();
            return outcome(booking.status() + "; emails=" + emails + "; sms=" + sms, emails == 2 && sms == 0);
        }));
        results.add(run("L8", "Create a guest with email \"ahmad.mail.com\"", "Rejected: invalid email", () -> {
            ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
            return expectFailure(InvalidEmailException.class,
                    () -> h.system.guests().register("Ahmad", "ahmad.mail.com", null, MembershipLevel.REGULAR));
        }));
    }

    // ---------------- Undo / redo ----------------

    private void undo() {
        results.add(run("U1", "After L5 (before cleaning): undo the check-out",
                "CHECKED_IN; room OCCUPIED; housekeeping task removed", () -> {
                    FullFlow f = fullFlow();
                    f.hotel.system.history().undo();
                    boolean task = f.hotel.system.housekeeping().hasOpenTaskFor(f.booking.id());
                    return outcome(f.booking.status() + "; room " + f.booking.room().status() + "; task=" + task,
                            f.booking.status() == BookingStatus.CHECKED_IN
                                    && f.booking.room().status() == RoomStatus.OCCUPIED && !task);
                }));
        results.add(run("U2", "Redo after U1", "CHECKED_OUT again; room DIRTY; task created again", () -> {
            FullFlow f = fullFlow();
            f.hotel.system.history().undo();
            f.hotel.system.history().redo();
            boolean task = f.hotel.system.housekeeping().hasOpenTaskFor(f.booking.id());
            return outcome(f.booking.status() + "; room " + f.booking.room().status() + "; task=" + task,
                    f.booking.status() == BookingStatus.CHECKED_OUT && f.booking.room().status() == RoomStatus.DIRTY && task);
        }));
        results.add(run("U3", "Cancel P1 on 1 March (refund 174.00 paid), then undo",
                "Refused: refunded cancellation cannot be undone; message explains why", () -> {
                    ScenarioHotel h = hotel(NEW_YEAR, PaymentProvider.PAYFAST);
                    Booking p1 = p1(h);
                    h.system.payments().pay(p1.id());
                    h.today(date(3, 1));
                    h.system.history().execute(new CancelBookingCommand(h.system.cancellations(), p1.id()));
                    ScenarioResultText refused = failureOf(UndoNotAllowedException.class, () -> h.system.history().undo());
                    return outcome("refund " + p1.refundedAmount() + "; " + refused.text + "; still " + p1.status(),
                            refused.ok && p1.status() == BookingStatus.CANCELLED && p1.refundedAmount().toString().equals("174.00"));
                }));
    }

    // ---------------- shared set-ups ----------------

    private ScenarioHotel hotel(LocalDate today, PaymentProvider provider) {
        return new ScenarioHotel(factory, today, provider);
    }

    private Booking p1(ScenarioHotel h) {
        return h.book(h.guest(MembershipLevel.REGULAR), 101, date(3, 10), date(3, 13));
    }

    private Booking p2(ScenarioHotel h) {
        return h.book(h.guest(MembershipLevel.SILVER), 201, date(11, 5), date(11, 7), Extra.EXTRA_BED);
    }

    private Booking p3(ScenarioHotel h) {
        return h.book(h.guest(MembershipLevel.GOLD), 301, date(7, 1), date(7, 9), Extra.AIRPORT_PICKUP, Extra.LATE_CHECKOUT);
    }

    private Booking y2(ScenarioHotel h) {
        return h.book(h.guest(MembershipLevel.REGULAR), 301, date(11, 1), date(11, 21));
    }

    private String declineMessage(ScenarioHotel h, Booking booking) {
        try {
            h.system.payments().pay(booking.id());
            return "not declined";
        } catch (PaymentDeclinedException declined) {
            return declined.getMessage();
        }
    }

    /** L5 through the receptionist commands, so U1/U2 can undo and redo it. */
    private FullFlow fullFlow() {
        ScenarioHotel h = hotel(date(3, 10), PaymentProvider.PAYFAST);
        CreateBookingCommand create = new CreateBookingCommand(h.system.bookings(),
                h.request(h.guest(MembershipLevel.REGULAR), 201, date(3, 10), date(3, 13)));
        h.system.history().execute(create);
        Booking booking = create.createdBooking();
        h.system.payments().pay(booking.id());
        h.system.history().execute(new CheckInCommand(h.system.stays(), booking.id()));
        h.today(date(3, 13));
        h.system.history().execute(new CheckOutCommand(h.system.stays(), booking.id()));
        return new FullFlow(h, booking);
    }

    private record FullFlow(ScenarioHotel hotel, Booking booking) {
    }

    // ---------------- result helpers ----------------

    private static LocalDate date(int month, int day) {
        return LocalDate.of(YEAR, month, day);
    }

    private static String refundText(Booking booking) {
        return booking.refund()
                .map(r -> r.amount() + " (" + r.rate().movePointRight(2).stripTrailingZeros().toPlainString() + "%)")
                .orElse("no refund");
    }

    private void check(String id, String scenario, String expected, Supplier<String> actual) {
        results.add(run(id, scenario, expected, () -> {
            String value = actual.get();
            return outcome(value, value.equals(expected));
        }));
    }

    private static ScenarioResult run(String id, String scenario, String expected, Supplier<Outcome> body) {
        try {
            Outcome outcome = body.get();
            return new ScenarioResult(id, scenario, expected, outcome.actual, outcome.passed);
        } catch (RuntimeException unexpected) {
            return new ScenarioResult(id, scenario, expected,
                    "unexpected " + unexpected.getClass().getSimpleName() + ": " + unexpected.getMessage(), false);
        }
    }

    private static Outcome outcome(String actual, boolean passed) {
        return new Outcome(actual, passed);
    }

    private static Outcome expectFailure(Class<? extends HotelException> type, Runnable action) {
        ScenarioResultText result = failureOf(type, action);
        return outcome(result.text, result.ok);
    }

    private static ScenarioResultText failureOf(Class<? extends HotelException> type, Runnable action) {
        try {
            action.run();
            return new ScenarioResultText("accepted (no error)", false);
        } catch (HotelException e) {
            return new ScenarioResultText("Rejected [" + e.getClass().getSimpleName() + "]: " + e.getMessage(),
                    type.isAssignableFrom(e.getClass()));
        }
    }

    private record Outcome(String actual, boolean passed) {
    }

    private record ScenarioResultText(String text, boolean ok) {
    }
}
