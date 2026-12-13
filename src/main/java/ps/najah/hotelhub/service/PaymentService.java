package ps.najah.hotelhub.service;

import ps.najah.hotelhub.event.BookingEventPublisher;
import ps.najah.hotelhub.event.BookingEventType;
import ps.najah.hotelhub.exception.NotFoundException;
import ps.najah.hotelhub.exception.PaymentDeclinedException;
import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.Money;
import ps.najah.hotelhub.model.PaymentReceipt;
import ps.najah.hotelhub.payment.PaymentGateway;
import ps.najah.hotelhub.payment.PaymentGatewayRegistry;
import ps.najah.hotelhub.repository.BookingRepository;

import java.time.Clock;
import java.time.LocalDate;

/** Charges bookings through the configured gateway and refunds through the gateway that was charged. */
public final class PaymentService {
    private final BookingRepository bookings;
    private final PaymentGatewayRegistry gateways;
    private final EventFactory events;
    private final Clock clock;

    public PaymentService(BookingRepository bookings, PaymentGatewayRegistry gateways,
                          BookingEventPublisher publisher, Clock clock) {
        this.bookings = bookings;
        this.gateways = gateways;
        this.events = new EventFactory(publisher, clock);
        this.clock = clock;
    }

    /** PENDING -> CONFIRMED. A decline leaves the booking PENDING and is rethrown with a clear message. */
    public PaymentReceipt pay(String bookingId) {
        Booking booking = bookings.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("No booking with id " + bookingId));
        PaymentGateway gateway = gateways.active();
        try {
            booking.confirmPayment(() -> new PaymentReceipt(gateway.provider(),
                    gateway.charge(booking.total(), booking.id()), booking.total(), LocalDate.now(clock)));
        } catch (PaymentDeclinedException declined) {
            events.publish(BookingEventType.PAYMENT_DECLINED, booking, declined.getMessage());
            throw declined;
        }
        events.publish(BookingEventType.CONFIRMED, booking, "paid " + booking.total() + " via "
                + gateway.provider().displayName());
        return booking.payment().orElseThrow();
    }

    /** Sends money back through the provider of the original payment. Zero amounts are not sent. */
    public void refund(PaymentReceipt original, Money amount) {
        if (amount.isPositive()) {
            gateways.gatewayFor(original.provider()).refund(original.transactionId(), amount);
        }
    }
}
