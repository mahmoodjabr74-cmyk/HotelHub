package ps.najah.hotelhub.payment;

import ps.najah.hotelhub.exception.NotFoundException;
import ps.najah.hotelhub.model.PaymentProvider;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** All configured gateways plus the one currently selected by configuration or by the manager. */
public final class PaymentGatewayRegistry {
    private final Map<PaymentProvider, PaymentGateway> gateways = new EnumMap<>(PaymentProvider.class);
    private PaymentProvider active;

    public PaymentGatewayRegistry(List<PaymentGateway> gateways, PaymentProvider active) {
        gateways.forEach(gateway -> this.gateways.put(gateway.provider(), gateway));
        switchTo(active);
    }

    public PaymentGateway active() {
        return gateways.get(active);
    }

    public PaymentProvider activeProvider() {
        return active;
    }

    public PaymentGateway gatewayFor(PaymentProvider provider) {
        PaymentGateway gateway = gateways.get(provider);
        if (gateway == null) {
            throw new NotFoundException("Payment provider " + provider + " is not configured.");
        }
        return gateway;
    }

    public void switchTo(PaymentProvider provider) {
        gatewayFor(provider);
        active = provider;
    }

    public Set<PaymentProvider> providers() {
        return java.util.Collections.unmodifiableSet(gateways.keySet());
    }
}
