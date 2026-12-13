package ps.najah.hotelhub.pricing;

import ps.najah.hotelhub.model.Booking;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Strategy pattern: which share of the total is refunded when a confirmed booking is cancelled. */
public interface RefundPolicy {
    String name();

    BigDecimal refundRate(Booking booking, LocalDate cancelledOn);
}
