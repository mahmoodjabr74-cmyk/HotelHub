package ps.najah.hotelhub.pricing;

import ps.najah.hotelhub.model.DateRange;
import ps.najah.hotelhub.model.Extra;
import ps.najah.hotelhub.model.MembershipLevel;
import ps.najah.hotelhub.model.Money;
import ps.najah.hotelhub.model.PriceQuote;
import ps.najah.hotelhub.model.Room;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Calculates a total in the required order: subtotal (decorators) -> policy adjustments (strategy)
 * -> VAT x1.16 -> one final rounding to 2 decimals HALF_UP.
 */
public final class PricingService {
    private static final BigDecimal VAT = new BigDecimal("1.16");

    private final ActivePricingPolicy activePolicy;
    private final ExtrasDecoratorChain extras;

    public PricingService(ActivePricingPolicy activePolicy, ExtrasDecoratorChain extras) {
        this.activePolicy = activePolicy;
        this.extras = extras;
    }

    public PriceQuote quote(Room room, DateRange stay, Set<Extra> selectedExtras, MembershipLevel membership) {
        PricingPolicy policy = activePolicy.current();
        PriceCalculator calculator = extras.wrap(new RoomChargeCalculator(room, stay.nights()), selectedExtras, stay.nights());
        Money subtotal = calculator.subtotal();
        BigDecimal adjusted = policy.adjust(subtotal.amount(), new PricingContext(stay, membership));
        Money total = Money.of(adjusted.multiply(VAT));
        return new PriceQuote(subtotal, total, policy.name(), calculator.breakdown());
    }
}
