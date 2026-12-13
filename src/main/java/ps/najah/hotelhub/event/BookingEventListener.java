package ps.najah.hotelhub.event;

/** Observer pattern observer. */
public interface BookingEventListener {
    void onEvent(BookingEvent event);
}
