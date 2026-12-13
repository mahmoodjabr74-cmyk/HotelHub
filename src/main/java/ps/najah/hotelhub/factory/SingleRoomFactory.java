package ps.najah.hotelhub.factory;

import ps.najah.hotelhub.model.SingleRoom;
import ps.najah.hotelhub.model.Room;
import ps.najah.hotelhub.model.RoomStatus;

/** Concrete creator for SINGLE lines in rooms.txt. */
public final class SingleRoomFactory extends RoomFactory {
    @Override
    public String typeCode() {
        return "SINGLE";
    }

    @Override
    protected Room createRoom(int number, RoomStatus status) {
        return new SingleRoom(number, status);
    }
}
