package ps.najah.hotelhub.pricing;

import java.math.BigDecimal;
import java.util.List;

/** Concrete strategy: applies its adjustments in the given order (summer, long stay, membership). */
public final class StandardPricingPolicy implements PricingPolicy {
    private final List<PriceAdjustment> adjustments;

    public StandardPricingPolicy(List<PriceAdjustment> adjustments) {
        this.adjustments = List.copyOf(adjustments);
    }

    @Override
    public String name() {
        return "Standard";
    }

    @Override
    public BigDecimal adjust(BigDecimal subtotal, PricingContext context) {
        BigDecimal running = subtotal;
        for (PriceAdjustment adjustment : adjustments) {
            running = adjustment.apply(running, context);
        }
        return running;
    }
}
