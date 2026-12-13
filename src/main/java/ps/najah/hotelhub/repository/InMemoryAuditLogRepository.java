package ps.najah.hotelhub.repository;

import ps.najah.hotelhub.model.AuditEntry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** In-memory audit log. Entries can be appended, never changed. */
public final class InMemoryAuditLogRepository implements AuditLogRepository {
    private final List<AuditEntry> entries = new ArrayList<>();

    @Override
    public void append(AuditEntry entry) {
        entries.add(entry);
    }

    @Override
    public List<AuditEntry> findAll() {
        return Collections.unmodifiableList(entries);
    }
}
