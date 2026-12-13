package ps.najah.hotelhub.notification;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/** Demo e-mail channel: prints the message instead of using SMTP and remembers recipients. */
public final class ConsoleEmailSender implements EmailSender, MessageLog {
    private final PrintStream out;
    private final List<String> recipients = new ArrayList<>();

    public ConsoleEmailSender(PrintStream out) {
        this.out = out;
    }

    @Override
    public void send(String to, String subject, String body) {
        recipients.add(to);
        out.println("  [EMAIL to " + to + "] " + subject + " - " + body);
    }

    @Override
    public long countSentTo(String recipient) {
        return recipients.stream().filter(recipient::equals).count();
    }

    @Override
    public long totalSent() {
        return recipients.size();
    }
}
