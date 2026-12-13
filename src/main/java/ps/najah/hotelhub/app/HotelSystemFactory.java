package ps.najah.hotelhub.app;

import ps.najah.hotelhub.model.PaymentProvider;

/** Builds a fresh, empty HotelHub (used by the acceptance runner: one clean hotel per scenario). */
@FunctionalInterface
public interface HotelSystemFactory {
    HotelSystem create(AdjustableClock clock, PaymentProvider provider);
}
