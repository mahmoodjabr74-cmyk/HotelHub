package ps.najah.hotelhub.notification;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/** Demo SMS channel: prints the message and remembers recipients. */
public final class ConsoleSmsSender implements SmsSender, MessageLog {
    private final PrintStream out;
    private final List<String> recipients = new ArrayList<>();

    public ConsoleSmsSender(PrintStream out) {
        this.out = out;
    }

    @Override
    public void send(String phoneNumber, String text) {
        recipients.add(phoneNumber);
        out.println("  [SMS to " + phoneNumber + "] " + text);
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
