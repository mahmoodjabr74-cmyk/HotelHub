package ps.najah.hotelhub.pricing;

import java.math.BigDecimal;

/** Concrete strategy: replaces every standard adjustment with a single x0.85. */
public final class RamadanOfferPolicy implements PricingPolicy {
    private static final BigDecimal FACTOR = new BigDecimal("0.85");

    @Override
    public String name() {
        return "Ramadan Offer";
    }

    @Override
    public BigDecimal adjust(BigDecimal subtotal, PricingContext context) {
        return subtotal.multiply(FACTOR);
    }
}
