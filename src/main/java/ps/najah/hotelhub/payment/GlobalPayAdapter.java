package ps.najah.hotelhub.payment;

import com.thirdparty.GlobalPayGateway;
import ps.najah.hotelhub.exception.PaymentDeclinedException;
import ps.najah.hotelhub.model.Money;
import ps.najah.hotelhub.model.PaymentProvider;

import java.util.Map;

/**
 * Adapter for the GlobalPay SDK: catches the SDK's checked GlobalPayException and rethrows our own
 * exception with a translated message. The SDK exception is not attached as a cause, so it cannot leak.
 */
public final class GlobalPayAdapter implements PaymentGateway {
    private static final Map<String, String> REASONS = Map.of(
            "over limit", "amount is above the GlobalPay limit of 3,000.00",
            "invalid amount", "invalid amount");

    private final GlobalPayGateway sdk;
    private final String apiToken;
    private final String currency;

    public GlobalPayAdapter(GlobalPayGateway sdk, String apiToken, String currency) {
        this.sdk = sdk;
        this.apiToken = apiToken;
        this.currency = currency;
    }

    @Override
    public PaymentProvider provider() {
        return PaymentProvider.GLOBALPAY;
    }

    @Override
    public String charge(Money amount, String reference) {
        try {
            return sdk.charge(apiToken, amount.amount(), currency, reference);
        } catch (GlobalPayGateway.GlobalPayException e) {
            throw new PaymentDeclinedException("Payment declined by GlobalPay: " + translate(e.getMessage()));
        }
    }

    @Override
    public void refund(String transactionId, Money amount) {
        try {
            sdk.refund(apiToken, transactionId, amount.amount());
        } catch (GlobalPayGateway.GlobalPayException e) {
            throw new PaymentDeclinedException("Refund rejected by GlobalPay: " + translate(e.getMessage()));
        }
    }

    private static String translate(String sdkMessage) {
        String text = sdkMessage == null ? "" : sdkMessage.toLowerCase();
        return REASONS.entrySet().stream()
                .filter(entry -> text.contains(entry.getKey()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse("the provider rejected the transaction");
    }
}
