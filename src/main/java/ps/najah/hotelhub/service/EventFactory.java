package ps.najah.hotelhub.service;

import ps.najah.hotelhub.event.BookingEvent;
import ps.najah.hotelhub.event.BookingEventPublisher;
import ps.najah.hotelhub.event.BookingEventType;
import ps.najah.hotelhub.model.Booking;

import java.time.Clock;
import java.time.LocalDateTime;

/** Small helper shared by services: stamps an event with the clock time and publishes it. */
final class EventFactory {
    private final BookingEventPublisher publisher;
    private final Clock clock;

    EventFactory(BookingEventPublisher publisher, Clock clock) {
        this.publisher = publisher;
        this.clock = clock;
    }

    void publish(BookingEventType type, Booking booking, String detail) {
        publisher.publish(new BookingEvent(type, booking, LocalDateTime.now(clock), detail));
    }
}
