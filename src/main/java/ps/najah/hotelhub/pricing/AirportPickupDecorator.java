package ps.najah.hotelhub.pricing;

import ps.najah.hotelhub.model.Money;

/** Airport pickup: 20 once. */
public final class AirportPickupDecorator extends ExtraDecorator {
    private static final Money FEE = Money.of(20);

    public AirportPickupDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected Money extraCharge() {
        return FEE;
    }

    @Override
    protected String label() {
        return "Airport pickup";
    }
}
