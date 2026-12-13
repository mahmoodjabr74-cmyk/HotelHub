package ps.najah.hotelhub.pricing;

import ps.najah.hotelhub.model.Booking;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** 7+ days before check-in: 100%, 2-6 days: 50%, fewer than 2 days: 0%. */
public final class NoticePeriodRefundPolicy implements RefundPolicy {
    private static final BigDecimal FULL = BigDecimal.ONE;
    private static final BigDecimal HALF = new BigDecimal("0.50");

    @Override
    public String name() {
        return "Notice period";
    }

    @Override
    public BigDecimal refundRate(Booking booking, LocalDate cancelledOn) {
        long daysBefore = ChronoUnit.DAYS.between(cancelledOn, booking.stay().checkIn());
        if (daysBefore >= 7) {
            return FULL;
        }
        return daysBefore >= 2 ? HALF : BigDecimal.ZERO;
    }
}
