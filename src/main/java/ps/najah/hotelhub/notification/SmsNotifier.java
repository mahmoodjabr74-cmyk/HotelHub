package ps.najah.hotelhub.notification;

import ps.najah.hotelhub.event.BookingEvent;
import ps.najah.hotelhub.event.BookingEventListener;
import ps.najah.hotelhub.model.Booking;

/** Observer: sends an SMS only when the guest has a phone number. */
public final class SmsNotifier implements BookingEventListener {
    private final SmsSender sender;

    public SmsNotifier(SmsSender sender) {
        this.sender = sender;
    }

    @Override
    public void onEvent(BookingEvent event) {
        Booking booking = event.booking();
        booking.guest().phone().ifPresent(phone ->
                sender.send(phone.value(), "HotelHub " + booking.id() + ": " + event.type().guestMessage()));
    }
}
