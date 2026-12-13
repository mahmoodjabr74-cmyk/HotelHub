package ps.najah.hotelhub.repository;

import ps.najah.hotelhub.model.Room;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** In-memory rooms, ordered by room number. */
public final class InMemoryRoomRepository implements RoomRepository {
    private final Map<Integer, Room> rooms = new TreeMap<>();

    @Override
    public void save(Room room) {
        rooms.put(room.number(), room);
    }

    @Override
    public Optional<Room> findByNumber(int number) {
        return Optional.ofNullable(rooms.get(number));
    }

    @Override
    public List<Room> findAll() {
        return List.copyOf(rooms.values());
    }
}
