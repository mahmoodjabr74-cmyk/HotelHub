package ps.najah.hotelhub.model;

/** Suite: 150 per night, butler service 30 per night, welcome basket 25 once per booking. */
public final class SuiteRoom extends Room {
    private static final Money NIGHTLY_RATE = Money.of(150);
    private static final Money BUTLER_PER_NIGHT = Money.of(30);
    private static final Money WELCOME_BASKET = Money.of(25);

    public SuiteRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String typeName() {
        return "Suite";
    }

    @Override
    public Money chargesFor(int nights) {
        return NIGHTLY_RATE.times(nights).plus(BUTLER_PER_NIGHT.times(nights)).plus(WELCOME_BASKET);
    }
}
