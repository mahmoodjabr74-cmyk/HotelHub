package ps.najah.hotelhub.notification;

import ps.najah.hotelhub.event.BookingEvent;
import ps.najah.hotelhub.event.BookingEventListener;
import ps.najah.hotelhub.model.Booking;

/** Observer: e-mails the guest whenever the booking changes state. */
public final class EmailNotifier implements BookingEventListener {
    private final EmailSender sender;

    public EmailNotifier(EmailSender sender) {
        this.sender = sender;
    }

    @Override
    public void onEvent(BookingEvent event) {
        Booking booking = event.booking();
        sender.send(booking.guest().email().value(),
                "Booking " + booking.id() + ": " + booking.status(),
                "Dear " + booking.guest().name() + ", " + event.type().guestMessage());
    }
}
