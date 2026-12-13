package ps.najah.hotelhub.pricing;

import ps.najah.hotelhub.model.MembershipLevel;

import java.util.EnumMap;
import java.util.Map;

/** Chooses the refund strategy for a membership level (table lookup, no branching). */
public final class RefundPolicySelector {
    private final RefundPolicy defaultPolicy;
    private final Map<MembershipLevel, RefundPolicy> perLevel;

    public RefundPolicySelector(RefundPolicy defaultPolicy, Map<MembershipLevel, RefundPolicy> perLevel) {
        this.defaultPolicy = defaultPolicy;
        this.perLevel = perLevel.isEmpty() ? new EnumMap<>(MembershipLevel.class) : new EnumMap<>(perLevel);
    }

    public RefundPolicy policyFor(MembershipLevel level) {
        return perLevel.getOrDefault(level, defaultPolicy);
    }
}
