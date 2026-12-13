package ps.najah.hotelhub.repository;

import ps.najah.hotelhub.model.Booking;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** In-memory bookings, in creation order. */
public final class InMemoryBookingRepository implements BookingRepository {
    private final Map<String, Booking> bookings = new LinkedHashMap<>();

    @Override
    public void save(Booking booking) {
        bookings.put(booking.id(), booking);
    }

    @Override
    public void delete(String bookingId) {
        bookings.remove(bookingId);
    }

    @Override
    public Optional<Booking> findById(String id) {
        return Optional.ofNullable(bookings.get(id));
    }

    @Override
    public List<Booking> findByRoom(int roomNumber) {
        return bookings.values().stream()
                .filter(booking -> booking.room().number() == roomNumber)
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public List<Booking> findAll() {
        return List.copyOf(bookings.values());
    }
}
