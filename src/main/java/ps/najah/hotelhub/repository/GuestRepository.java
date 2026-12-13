package ps.najah.hotelhub.repository;

import ps.najah.hotelhub.model.Guest;

import java.util.List;
import java.util.Optional;

/** Storage port for guests. */
public interface GuestRepository {
    void save(Guest guest);

    Optional<Guest> findById(String id);

    List<Guest> findAll();
}
