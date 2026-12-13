package ps.najah.hotelhub.pricing;

import ps.najah.hotelhub.model.Money;

/** Late checkout: 25 once. */
public final class LateCheckoutDecorator extends ExtraDecorator {
    private static final Money FEE = Money.of(25);

    public LateCheckoutDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected Money extraCharge() {
        return FEE;
    }

    @Override
    protected String label() {
        return "Late checkout";
    }
}
