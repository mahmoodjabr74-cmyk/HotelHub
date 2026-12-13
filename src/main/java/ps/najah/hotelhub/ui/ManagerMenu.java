package ps.najah.hotelhub.ui;

import ps.najah.hotelhub.app.HotelSystem;
import ps.najah.hotelhub.model.PaymentProvider;
import ps.najah.hotelhub.pricing.PricingPolicy;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** Manager role: pricing policy, payment provider, monthly report, audit log, demo date. */
public final class ManagerMenu extends ConsoleMenu {
    private final HotelSystem system;

    public ManagerMenu(ConsoleIO io, HotelSystem system) {
        super(io, "Manager");
        this.system = system;
        option("1", "Switch pricing policy", this::switchPricing);
        option("2", "Switch payment provider", this::switchProvider);
        option("3", "Monthly report", this::report);
        option("4", "View audit log", () -> system.auditLog().entries().forEach(e -> io.println("  " + e)));
        option("5", "Set simulated today's date", this::setDate);
        option("6", "Use the real date again", () -> {
            system.clock().useRealTime();
            io.success("Today is " + LocalDate.now(system.clock()));
        });
        option("7", "List all bookings", () -> system.bookings().all().forEach(b -> io.println("  " + b)));
    }

    @Override
    protected String status() {
        return "Pricing: " + system.pricing().current().name()
                + " | Payments: " + system.paymentProviders().activeProvider().displayName();
    }

    private void switchPricing() {
        List<PricingPolicy> policies = system.pricing().available();
        for (int i = 0; i < policies.size(); i++) {
            io.println("  " + (i + 1) + ") " + policies.get(i).name());
        }
        int choice = io.integer("Policy number: ");
        if (choice < 1 || choice > policies.size()) {
            throw new IllegalArgumentException("No policy number " + choice + ".");
        }
        system.pricing().activate(policies.get(choice - 1));
        io.success("New bookings now use " + system.pricing().current().name()
                + ". Existing bookings keep their price.");
    }

    private void switchProvider() {
        io.println("  Providers: " + system.paymentProviders().providers());
        PaymentProvider provider = PaymentProvider.valueOf(io.line("Provider: ").trim().toUpperCase(Locale.ROOT));
        system.paymentProviders().switchTo(provider);
        io.success("Payments now go through " + provider.displayName() + ".");
    }

    private void report() {
        List<String> destinations = system.reports().generate(io.month("Month"));
        io.success("Report exported to " + String.join(" and ", destinations));
    }

    private void setDate() {
        system.clock().setToday(io.date("Today's date"));
        io.success("Today is now " + LocalDate.now(system.clock()) + " (simulated).");
    }
}
