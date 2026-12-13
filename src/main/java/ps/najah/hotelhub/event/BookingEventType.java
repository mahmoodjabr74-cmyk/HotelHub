package ps.najah.hotelhub.event;

/** Things that happen to a booking. Each type carries the text guests are sent. */
public enum BookingEventType {
    CREATED("Your booking has been created and is waiting for payment."),
    CONFIRMED("Your payment was received; your booking is confirmed."),
    PAYMENT_DECLINED("Your payment was declined; the booking is still pending."),
    CHECKED_IN("Welcome! You are checked in."),
    CHECKED_OUT("You are checked out. Thank you for staying with us."),
    CANCELLED("Your booking has been cancelled."),
    NO_SHOW("You did not arrive; the booking was marked as no-show.");

    private final String guestMessage;

    BookingEventType(String guestMessage) {
        this.guestMessage = guestMessage;
    }

    public String guestMessage() {
        return guestMessage;
    }
}
