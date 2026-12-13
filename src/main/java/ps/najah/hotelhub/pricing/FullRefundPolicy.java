package ps.najah.hotelhub.pricing;

import ps.najah.hotelhub.model.Booking;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Always 100%. Used for GOLD members. */
public final class FullRefundPolicy implements RefundPolicy {
    @Override
    public String name() {
        return "Full refund";
    }

    @Override
    public BigDecimal refundRate(Booking booking, LocalDate cancelledOn) {
        return BigDecimal.ONE;
    }
}
