package ps.najah.hotelhub.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/** Result of cancelling a paid booking. An amount of zero means nothing was paid back. */
public record RefundRecord(Money amount, BigDecimal rate, String policyName, LocalDate refundedOn) {
    public RefundRecord {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(rate, "rate");
        Objects.requireNonNull(policyName, "policyName");
        Objects.requireNonNull(refundedOn, "refundedOn");
    }

    public boolean moneyWasReturned() {
        return amount.isPositive();
    }
}
