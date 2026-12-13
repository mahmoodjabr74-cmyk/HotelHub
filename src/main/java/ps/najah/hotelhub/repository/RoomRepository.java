package ps.najah.hotelhub.repository;

import ps.najah.hotelhub.model.Room;

import java.util.List;
import java.util.Optional;

/** Storage port for rooms. */
public interface RoomRepository {
    void save(Room room);

    Optional<Room> findByNumber(int number);

    List<Room> findAll();
}
