package ps.najah.hotelhub.model;

/** Double room: 80 per night plus breakfast for two at 10 per night. */
public final class DoubleRoom extends Room {
    private static final Money NIGHTLY_RATE = Money.of(80);
    private static final Money BREAKFAST_PER_NIGHT = Money.of(10);

    public DoubleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String typeName() {
        return "Double";
    }

    @Override
    public Money chargesFor(int nights) {
        return NIGHTLY_RATE.times(nights).plus(BREAKFAST_PER_NIGHT.times(nights));
    }
}
