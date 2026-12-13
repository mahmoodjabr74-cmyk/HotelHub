package ps.najah.hotelhub.model;

import java.math.BigDecimal;

/** Membership level of a guest. Each level carries its own price factor, so no code branches on the level. */
public enum MembershipLevel {
    REGULAR("1.00"),
    SILVER("0.95"),
    GOLD("0.90");

    private final BigDecimal priceFactor;

    MembershipLevel(String priceFactor) {
        this.priceFactor = new BigDecimal(priceFactor);
    }

    public BigDecimal priceFactor() {
        return priceFactor;
    }
}
