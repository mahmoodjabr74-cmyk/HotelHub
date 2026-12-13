package ps.najah.hotelhub.service;

import ps.najah.hotelhub.model.MonthlyReport;

/** Somewhere a monthly report is sent (console, text file...). Returns where it went. */
public interface ReportExporter {
    String export(MonthlyReport report);
}
