package ps.najah.hotelhub.payment;

import com.thirdparty.PayFastClient;
import ps.najah.hotelhub.exception.PaymentDeclinedException;
import ps.najah.hotelhub.model.Money;
import ps.najah.hotelhub.model.PaymentProvider;

import java.util.Map;
import java.util.UUID;

/**
 * Adapter for the PayFast SDK: converts Money to cents and the SDK's int result codes to our exception.
 * PayFast returns no transaction id, so the adapter creates its own reference.
 */
public final class PayFastAdapter implements PaymentGateway {
    private static final int SUCCESS = 0;
    private static final Map<Integer, String> ERRORS = Map.of(
            402, "invalid amount",
            451, "amount is above the PayFast limit of 5,000.00");

    private final PayFastClient client;
    private final String merchantKey;
    private final String currency;

    public PayFastAdapter(PayFastClient client, String merchantKey, String currency) {
        this.client = client;
        this.merchantKey = merchantKey;
        this.currency = currency;
    }

    @Override
    public PaymentProvider provider() {
        return PaymentProvider.PAYFAST;
    }

    @Override
    public String charge(Money amount, String reference) {
        check(client.makeTxn(merchantKey, toCents(amount), currency), "Payment declined by PayFast");
        return "PF-" + UUID.randomUUID();
    }

    @Override
    public void refund(String transactionId, Money amount) {
        check(client.reverseTxn(merchantKey, toCents(amount)), "Refund rejected by PayFast");
    }

    private static long toCents(Money amount) {
        return amount.amount().movePointRight(2).longValueExact();
    }

    private static void check(int code, String prefix) {
        if (code != SUCCESS) {
            throw new PaymentDeclinedException(prefix + ": " + ERRORS.getOrDefault(code, "unexpected error"));
        }
    }
}
