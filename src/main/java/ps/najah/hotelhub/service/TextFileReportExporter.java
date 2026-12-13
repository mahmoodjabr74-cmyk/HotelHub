package ps.najah.hotelhub.service;

import ps.najah.hotelhub.exception.ReportExportException;
import ps.najah.hotelhub.model.MonthlyReport;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Writes report-YYYY-MM.txt into the configured folder. */
public final class TextFileReportExporter implements ReportExporter {
    private final Path directory;

    public TextFileReportExporter(Path directory) {
        this.directory = directory;
    }

    @Override
    public String export(MonthlyReport report) {
        Path file = directory.resolve("report-" + report.month() + ".txt");
        try {
            Files.createDirectories(directory);
            Files.writeString(file, report.toText(), StandardCharsets.UTF_8);
            return file.toAbsolutePath().toString();
        } catch (IOException e) {
            throw new ReportExportException("Could not write " + file + ": " + e.getMessage(), e);
        }
    }
}
