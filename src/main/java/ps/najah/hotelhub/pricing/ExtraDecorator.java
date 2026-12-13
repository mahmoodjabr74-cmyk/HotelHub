package ps.najah.hotelhub.pricing;

import ps.najah.hotelhub.model.Money;

import java.util.Objects;

/** Decorator pattern base decorator: wraps any PriceCalculator and adds one extra on top. */
public abstract class ExtraDecorator implements PriceCalculator {
    private final PriceCalculator wrapped;

    protected ExtraDecorator(PriceCalculator wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped, "wrapped");
    }

    protected abstract Money extraCharge();

    protected abstract String label();

    @Override
    public final Money subtotal() {
        return wrapped.subtotal().plus(extraCharge());
    }

    @Override
    public final String breakdown() {
        return wrapped.breakdown() + " + " + label() + " (" + extraCharge() + ")";
    }
}
