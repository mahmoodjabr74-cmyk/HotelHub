package ps.najah.hotelhub.pricing;

import java.math.BigDecimal;

/** Membership discount: the factor comes from the MembershipLevel itself (REGULAR 1.00, SILVER 0.95, GOLD 0.90). */
public final class MembershipAdjustment implements PriceAdjustment {
    @Override
    public BigDecimal apply(BigDecimal amount, PricingContext context) {
        return amount.multiply(context.membership().priceFactor());
    }
}
