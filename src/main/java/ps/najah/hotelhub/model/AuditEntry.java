package ps.najah.hotelhub.model;

import java.time.LocalDateTime;
import java.util.Objects;

/** One immutable line of the audit log. */
public record AuditEntry(LocalDateTime at, String category, String message) {
    public AuditEntry {
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(message, "message");
    }

    @Override
    public String toString() {
        return at + " [" + category + "] " + message;
    }
}
