package ps.najah.hotelhub.model;

import java.time.LocalDate;
import java.util.Objects;

/** Proof of a successful charge. Refunds go back through the same provider. */
public record PaymentReceipt(PaymentProvider provider, String transactionId, Money amount, LocalDate paidOn) {
    public PaymentReceipt {
        Objects.requireNonNull(provider, "provider");
        Objects.requireNonNull(transactionId, "transactionId");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(paidOn, "paidOn");
    }
}
