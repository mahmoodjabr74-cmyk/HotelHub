package ps.najah.hotelhub.pricing;

import java.math.BigDecimal;
import java.time.Month;
import java.util.EnumSet;
import java.util.Set;

/** x1.20 when check-in is in July or August. */
public final class SummerSeasonAdjustment implements PriceAdjustment {
    private static final Set<Month> SUMMER = EnumSet.of(Month.JULY, Month.AUGUST);
    private static final BigDecimal FACTOR = new BigDecimal("1.20");

    @Override
    public BigDecimal apply(BigDecimal amount, PricingContext context) {
        return SUMMER.contains(context.stay().checkIn().getMonth()) ? amount.multiply(FACTOR) : amount;
    }
}
