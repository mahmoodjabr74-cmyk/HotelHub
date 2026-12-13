package ps.najah.hotelhub.notification;

/** Outgoing SMS channel. */
public interface SmsSender {
    void send(String phoneNumber, String text);
}
