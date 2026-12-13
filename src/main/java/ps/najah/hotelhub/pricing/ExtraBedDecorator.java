package ps.najah.hotelhub.pricing;

import ps.najah.hotelhub.model.Money;

/** Extra bed: 15 per night. */
public final class ExtraBedDecorator extends ExtraDecorator {
    private static final Money PER_NIGHT = Money.of(15);
    private final int nights;

    public ExtraBedDecorator(PriceCalculator wrapped, int nights) {
        super(wrapped);
        this.nights = nights;
    }

    @Override
    protected Money extraCharge() {
        return PER_NIGHT.times(nights);
    }

    @Override
    protected String label() {
        return "Extra bed";
    }
}
