package ps.najah.hotelhub.service;

import ps.najah.hotelhub.model.AuditEntry;
import ps.najah.hotelhub.repository.AuditLogRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** Records what happened, with a timestamp taken from the injected clock. */
public final class AuditLog {
    private final AuditLogRepository repository;
    private final Clock clock;

    public AuditLog(AuditLogRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public void record(String category, String message) {
        repository.append(new AuditEntry(LocalDateTime.now(clock), category, message));
    }

    public List<AuditEntry> entries() {
        return repository.findAll();
    }
}
