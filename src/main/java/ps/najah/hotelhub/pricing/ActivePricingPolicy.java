package ps.najah.hotelhub.pricing;

import java.util.List;
import java.util.Objects;

/** Holds the strategy that new bookings use; the manager can switch it at runtime. */
public final class ActivePricingPolicy {
    private final List<PricingPolicy> available;
    private PricingPolicy current;

    public ActivePricingPolicy(List<PricingPolicy> available) {
        if (available.isEmpty()) {
            throw new IllegalArgumentException("At least one pricing policy is required.");
        }
        this.available = List.copyOf(available);
        this.current = this.available.get(0);
    }

    public PricingPolicy current() {
        return current;
    }

    public List<PricingPolicy> available() {
        return available;
    }

    public void activate(PricingPolicy policy) {
        if (!available.contains(Objects.requireNonNull(policy, "policy"))) {
            throw new IllegalArgumentException("Unknown pricing policy: " + policy.name());
        }
        current = policy;
    }
}
