package ps.najah.hotelhub.payment;

import ps.najah.hotelhub.exception.PaymentDeclinedException;
import ps.najah.hotelhub.model.Money;
import ps.najah.hotelhub.model.PaymentProvider;

/**
 * Adapter pattern target: the only payment API the rest of HotelHub sees.
 * Implementations translate SDK error codes and exceptions into {@link PaymentDeclinedException}.
 */
public interface PaymentGateway {
    PaymentProvider provider();

    /** Charges the amount and returns a transaction id; throws PaymentDeclinedException when declined. */
    String charge(Money amount, String reference);

    /** Pays back part or all of an earlier charge; throws PaymentDeclinedException when rejected. */
    void refund(String transactionId, Money amount);
}
