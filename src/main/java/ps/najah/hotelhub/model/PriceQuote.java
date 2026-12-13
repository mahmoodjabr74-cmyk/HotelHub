package ps.najah.hotelhub.model;

import java.util.Objects;

/** Frozen price of a booking: computed once at creation, never recalculated. */
public record PriceQuote(Money subtotal, Money total, String policyName, String breakdown) {
    public PriceQuote {
        Objects.requireNonNull(subtotal, "subtotal");
        Objects.requireNonNull(total, "total");
        Objects.requireNonNull(policyName, "policyName");
        Objects.requireNonNull(breakdown, "breakdown");
    }
}
