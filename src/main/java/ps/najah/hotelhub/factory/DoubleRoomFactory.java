package ps.najah.hotelhub.factory;

import ps.najah.hotelhub.model.DoubleRoom;
import ps.najah.hotelhub.model.Room;
import ps.najah.hotelhub.model.RoomStatus;

/** Concrete creator for DOUBLE lines in rooms.txt. */
public final class DoubleRoomFactory extends RoomFactory {
    @Override
    public String typeCode() {
        return "DOUBLE";
    }

    @Override
    protected Room createRoom(int number, RoomStatus status) {
        return new DoubleRoom(number, status);
    }
}
