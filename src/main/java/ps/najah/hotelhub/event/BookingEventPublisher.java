package ps.najah.hotelhub.event;

/** What services depend on: they publish events without knowing who listens. */
public interface BookingEventPublisher {
    void publish(BookingEvent event);
}
