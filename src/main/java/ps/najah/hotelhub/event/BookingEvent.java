package ps.najah.hotelhub.event;

import ps.najah.hotelhub.model.Booking;

import java.time.LocalDateTime;
import java.util.Objects;

/** Immutable notification that something happened to a booking. */
public record BookingEvent(BookingEventType type, Booking booking, LocalDateTime at, String detail) {
    public BookingEvent {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(booking, "booking");
        Objects.requireNonNull(at, "at");
        detail = detail == null ? "" : detail;
    }
}
