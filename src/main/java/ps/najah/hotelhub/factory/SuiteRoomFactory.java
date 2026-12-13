package ps.najah.hotelhub.factory;

import ps.najah.hotelhub.model.SuiteRoom;
import ps.najah.hotelhub.model.Room;
import ps.najah.hotelhub.model.RoomStatus;

/** Concrete creator for SUITE lines in rooms.txt. */
public final class SuiteRoomFactory extends RoomFactory {
    @Override
    public String typeCode() {
        return "SUITE";
    }

    @Override
    protected Room createRoom(int number, RoomStatus status) {
        return new SuiteRoom(number, status);
    }
}
