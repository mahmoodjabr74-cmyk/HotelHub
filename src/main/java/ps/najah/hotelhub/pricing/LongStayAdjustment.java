package ps.najah.hotelhub.pricing;

import java.math.BigDecimal;

/** x0.90 for stays of 7 nights or more. */
public final class LongStayAdjustment implements PriceAdjustment {
    private static final int MIN_NIGHTS = 7;
    private static final BigDecimal FACTOR = new BigDecimal("0.90");

    @Override
    public BigDecimal apply(BigDecimal amount, PricingContext context) {
        return context.stay().nights() >= MIN_NIGHTS ? amount.multiply(FACTOR) : amount;
    }
}
