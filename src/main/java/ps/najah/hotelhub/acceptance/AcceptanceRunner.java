package ps.najah.hotelhub.acceptance;

import ps.najah.hotelhub.app.HotelSystemFactory;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;

/** "Run acceptance scenarios" menu option: prints each Appendix A result next to the expected one. */
public final class AcceptanceRunner {
    private final HotelSystemFactory factory;
    private final PrintStream out;

    public AcceptanceRunner(HotelSystemFactory factory, PrintStream out) {
        this.factory = factory;
        this.out = out;
    }

    /** @return true when every scenario passed */
    public boolean run() {
        List<ScenarioResult> results;
        PrintStream original = System.out;
        // the supplied SDKs print to System.out; hide that noise while the scenarios run
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            results = new AcceptanceScenarios(factory).runAll();
        } finally {
            System.setOut(original);
        }
        out.println();
        out.println("Appendix A - acceptance scenarios (dates in 2027)");
        out.println("-".repeat(100));
        for (ScenarioResult r : results) {
            out.println((r.passed() ? "PASS " : "FAIL ") + r.id() + "  " + r.scenario());
            out.println("      expected: " + r.expected());
            out.println("      actual  : " + r.actual());
        }
        long passed = results.stream().filter(ScenarioResult::passed).count();
        out.println("-".repeat(100));
        out.println("Result: " + passed + " / " + results.size() + " scenarios passed.");
        return passed == results.size();
    }
}
