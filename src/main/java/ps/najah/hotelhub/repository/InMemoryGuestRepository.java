package ps.najah.hotelhub.repository;

import ps.najah.hotelhub.model.Guest;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** In-memory guests, in registration order. */
public final class InMemoryGuestRepository implements GuestRepository {
    private final Map<String, Guest> guests = new LinkedHashMap<>();

    @Override
    public void save(Guest guest) {
        guests.put(guest.id(), guest);
    }

    @Override
    public Optional<Guest> findById(String id) {
        return Optional.ofNullable(guests.get(id));
    }

    @Override
    public List<Guest> findAll() {
        return List.copyOf(guests.values());
    }
}
