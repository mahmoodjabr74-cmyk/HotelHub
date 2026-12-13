package ps.najah.hotelhub.pricing;

import ps.najah.hotelhub.model.DateRange;
import ps.najah.hotelhub.model.MembershipLevel;

/** What a pricing policy may look at: the stay and the guest's membership. */
public record PricingContext(DateRange stay, MembershipLevel membership) {
}
