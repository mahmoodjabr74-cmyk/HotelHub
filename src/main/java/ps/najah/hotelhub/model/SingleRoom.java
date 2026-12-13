package ps.najah.hotelhub.model;

/** Single room: 50 per night. */
public final class SingleRoom extends Room {
    private static final Money NIGHTLY_RATE = Money.of(50);

    public SingleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String typeName() {
        return "Single";
    }

    @Override
    public Money chargesFor(int nights) {
        return NIGHTLY_RATE.times(nights);
    }
}
