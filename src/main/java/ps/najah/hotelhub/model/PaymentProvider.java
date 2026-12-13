package ps.najah.hotelhub.model;

/** Identifier of a configured payment provider. */
public enum PaymentProvider {
    PAYFAST("PayFast"),
    GLOBALPAY("GlobalPay");

    private final String displayName;

    PaymentProvider(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
