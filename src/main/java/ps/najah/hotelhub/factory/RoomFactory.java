package ps.najah.hotelhub.factory;

import ps.najah.hotelhub.model.Room;
import ps.najah.hotelhub.model.RoomStatus;

/**
 * Factory Method pattern creator. {@link #typeCode()} tells the loader which rooms.txt code this
 * factory handles; {@link #createRoom(int, RoomStatus)} is the factory method subclasses implement.
 * Adding a room type = one Room subclass + one factory registered in Main. The loader does not change.
 */
public abstract class RoomFactory {

    public abstract String typeCode();

    protected abstract Room createRoom(int number, RoomStatus status);

    /** Template step shared by all factories: validate, then call the factory method. */
    public final Room create(int number, RoomStatus status) {
        if (number <= 0) {
            throw new IllegalArgumentException("Room number must be positive.");
        }
        return createRoom(number, status);
    }
}
