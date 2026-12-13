package ps.najah.hotelhub.service;

import ps.najah.hotelhub.event.BookingEvent;
import ps.najah.hotelhub.event.BookingEventListener;

/** Observer: writes every booking event to the audit log. */
public final class AuditLogListener implements BookingEventListener {
    private final AuditLog auditLog;

    public AuditLogListener(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    @Override
    public void onEvent(BookingEvent event) {
        String detail = event.detail().isEmpty() ? "" : " - " + event.detail();
        auditLog.record("BOOKING", event.type() + " " + event.booking().id() + " (room "
                + event.booking().room().number() + ", status " + event.booking().status() + ")" + detail);
    }
}
