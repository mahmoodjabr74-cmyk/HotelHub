package ps.najah.hotelhub.repository;

import ps.najah.hotelhub.model.AuditEntry;

import java.util.List;

/** Append-only storage port for the audit log. */
public interface AuditLogRepository {
    void append(AuditEntry entry);

    List<AuditEntry> findAll();
}
