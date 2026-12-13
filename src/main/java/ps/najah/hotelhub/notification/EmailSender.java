package ps.najah.hotelhub.notification;

/** Outgoing e-mail channel. */
public interface EmailSender {
    void send(String to, String subject, String body);
}
