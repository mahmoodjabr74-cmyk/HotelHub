package ps.najah.hotelhub.repository;

import ps.najah.hotelhub.model.Booking;

import java.util.List;
import java.util.Optional;

/** Storage port for bookings. */
public interface BookingRepository {
    void save(Booking booking);

    void delete(String bookingId);

    Optional<Booking> findById(String id);

    List<Booking> findByRoom(int roomNumber);

    List<Booking> findAll();
}
