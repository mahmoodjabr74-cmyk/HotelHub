package ps.najah.hotelhub.pricing;

import ps.najah.hotelhub.model.Extra;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;

/**
 * Wraps a base calculator with one decorator per selected extra. The extra-to-decorator mapping is a
 * table lookup, so there is no if/switch chain; a new extra = one new decorator + one table entry.
 */
public final class ExtrasDecoratorChain {
    private final Map<Extra, BiFunction<PriceCalculator, Integer, PriceCalculator>> decorators = new EnumMap<>(Extra.class);

    public ExtrasDecoratorChain() {
        decorators.put(Extra.EXTRA_BED, ExtraBedDecorator::new);
        decorators.put(Extra.AIRPORT_PICKUP, (inner, nights) -> new AirportPickupDecorator(inner));
        decorators.put(Extra.LATE_CHECKOUT, (inner, nights) -> new LateCheckoutDecorator(inner));
    }

    public PriceCalculator wrap(PriceCalculator base, Set<Extra> extras, int nights) {
        PriceCalculator result = base;
        for (Extra extra : extras) {
            result = decorators.get(extra).apply(result, nights);
        }
        return result;
    }
}
