package ps.najah.hotelhub.pricing;

import java.math.BigDecimal;

/** One multiplicative rule of the Standard policy (summer, long stay, membership). */
public interface PriceAdjustment {
    BigDecimal apply(BigDecimal amount, PricingContext context);
}
