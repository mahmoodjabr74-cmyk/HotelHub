package ps.najah.hotelhub.notification;

/** Read-only view of what a channel has sent (used by the acceptance scenarios). */
public interface MessageLog {
    long countSentTo(String recipient);

    long totalSent();
}
