package ps.najah.hotelhub.service;

import ps.najah.hotelhub.event.BookingEventPublisher;
import ps.najah.hotelhub.event.BookingEventType;
import ps.najah.hotelhub.exception.NotFoundException;
import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.Money;
import ps.najah.hotelhub.model.PaymentReceipt;
import ps.najah.hotelhub.model.RefundRecord;
import ps.najah.hotelhub.pricing.RefundPolicy;
import ps.najah.hotelhub.pricing.RefundPolicySelector;
import ps.najah.hotelhub.repository.BookingRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

/** Cancels bookings. Paid bookings are refunded according to the guest's refund strategy. */
public final class CancellationService {
    private final BookingRepository bookings;
    private final PaymentService payments;
    private final RefundPolicySelector refundPolicies;
    private final EventFactory events;
    private final Clock clock;

    public CancellationService(BookingRepository bookings, PaymentService payments, RefundPolicySelector refundPolicies,
                               BookingEventPublisher publisher, Clock clock) {
        this.bookings = bookings;
        this.payments = payments;
        this.refundPolicies = refundPolicies;
        this.events = new EventFactory(publisher, clock);
        this.clock = clock;
    }

    public Booking cancel(String bookingId) {
        Booking booking = find(bookingId);
        LocalDate today = LocalDate.now(clock);
        booking.cancel(b -> b.payment().map(paid -> refund(b, paid, today)));
        String detail = booking.refund()
                .map(r -> "refund " + r.amount() + " (" + r.rate().movePointRight(2).stripTrailingZeros().toPlainString()
                        + "%, " + r.policyName() + ")")
                .orElse("unpaid booking, no refund needed");
        events.publish(BookingEventType.CANCELLED, booking, detail);
        return booking;
    }

    /** Undo of a cancellation; the CancelledState refuses it when money was already refunded. */
    public Booking undoCancel(String bookingId) {
        Booking booking = find(bookingId);
        booking.undoCancel();
        return booking;
    }

    private RefundRecord refund(Booking booking, PaymentReceipt paid, LocalDate today) {
        RefundPolicy policy = refundPolicies.policyFor(booking.guest().membership());
        BigDecimal rate = policy.refundRate(booking, today);
        Money amount = booking.total().times(rate);
        payments.refund(paid, amount);
        return new RefundRecord(amount, rate, policy.name(), today);
    }

    private Booking find(String bookingId) {
        return bookings.findById(bookingId).orElseThrow(() -> new NotFoundException("No booking with id " + bookingId));
    }
}
