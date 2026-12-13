package ps.najah.hotelhub.service;

import ps.najah.hotelhub.model.MonthlyReport;

import java.io.PrintStream;

/** Prints the report to the console. */
public final class ConsoleReportPrinter implements ReportExporter {
    private final PrintStream out;

    public ConsoleReportPrinter(PrintStream out) {
        this.out = out;
    }

    @Override
    public String export(MonthlyReport report) {
        out.print(report.toText());
        return "console";
    }
}
