package ps.najah.hotelhub.ui;

import ps.najah.hotelhub.acceptance.AcceptanceRunner;
import ps.najah.hotelhub.app.HotelSystem;

import java.time.LocalDate;

/** Start menu: pick a role, or run the Appendix A acceptance scenarios. */
public final class MainMenu extends ConsoleMenu {
    private final HotelSystem system;

    public MainMenu(ConsoleIO io, HotelSystem system, AcceptanceRunner acceptance) {
        super(io, "HotelHub - Nablus Grand Hotel");
        this.system = system;
        option("1", "Receptionist", new ReceptionistMenu(io, system)::run);
        option("2", "Housekeeping", new HousekeepingMenu(io, system)::run);
        option("3", "Manager", new ManagerMenu(io, system)::run);
        option("4", "Run acceptance scenarios", acceptance::run);
    }

    @Override
    protected String status() {
        return "Today: " + LocalDate.now(system.clock()) + (system.clock().isSimulated() ? " (simulated)" : "")
                + " | Pricing: " + system.pricing().current().name()
                + " | Payments: " + system.paymentProviders().activeProvider().displayName();
    }

    @Override
    public String toString() {
        return "MainMenu";
    }

    /** Runs until the user exits or input ends. */
    public void start() {
        try {
            run();
        } catch (EndOfInputException e) {
            io.println("");
        }
        io.println("Goodbye.");
    }
}
