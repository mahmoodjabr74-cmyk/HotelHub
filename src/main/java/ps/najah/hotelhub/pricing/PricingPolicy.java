package ps.najah.hotelhub.pricing;

import java.math.BigDecimal;

/** Strategy pattern: how the subtotal is adjusted before VAT. Never rounds. */
public interface PricingPolicy {
    String name();

    BigDecimal adjust(BigDecimal subtotal, PricingContext context);
}
