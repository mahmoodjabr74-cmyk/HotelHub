package ps.najah.hotelhub.service;

import ps.najah.hotelhub.exception.NotFoundException;
import ps.najah.hotelhub.model.Room;
import ps.najah.hotelhub.repository.RoomRepository;

import java.util.List;

/** Read access to the room inventory. */
public final class RoomService {
    private final RoomRepository rooms;

    public RoomService(RoomRepository rooms) {
        this.rooms = rooms;
    }

    public List<Room> all() {
        return rooms.findAll();
    }

    public Room find(int number) {
        return rooms.findByNumber(number).orElseThrow(() -> new NotFoundException("No room number " + number));
    }
}
