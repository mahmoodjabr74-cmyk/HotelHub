package ps.najah.hotelhub.pricing;

import ps.najah.hotelhub.model.Money;
import ps.najah.hotelhub.model.Room;

/** Decorator pattern concrete component: the room charges only. */
public final class RoomChargeCalculator implements PriceCalculator {
    private final Room room;
    private final int nights;

    public RoomChargeCalculator(Room room, int nights) {
        this.room = room;
        this.nights = nights;
    }

    @Override
    public Money subtotal() {
        return room.chargesFor(nights);
    }

    @Override
    public String breakdown() {
        return room.typeName() + " x" + nights + " nights (" + subtotal() + ")";
    }
}
