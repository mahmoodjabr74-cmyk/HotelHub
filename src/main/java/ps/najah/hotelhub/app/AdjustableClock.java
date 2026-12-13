package ps.najah.hotelhub.app;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

/**
 * A java.time.Clock whose "today" can be changed. Every service receives it through its constructor,
 * so the manager (and the acceptance scenarios) can demonstrate date rules such as the summer season,
 * check-in day or refund notice periods on any date.
 */
public final class AdjustableClock extends Clock {
    private static final LocalTime SIMULATED_TIME = LocalTime.of(9, 0);

    private final ZoneId zone;
    private Instant simulated;

    private AdjustableClock(ZoneId zone, Instant simulated) {
        this.zone = zone;
        this.simulated = simulated;
    }

    /** Follows the real system time until a date is simulated. */
    public static AdjustableClock systemDefault() {
        return new AdjustableClock(ZoneId.systemDefault(), null);
    }

    public static AdjustableClock fixedAt(LocalDate date) {
        AdjustableClock clock = new AdjustableClock(ZoneId.systemDefault(), null);
        clock.setToday(date);
        return clock;
    }

    public void setToday(LocalDate date) {
        simulated = date.atTime(SIMULATED_TIME).atZone(zone).toInstant();
    }

    public void useRealTime() {
        simulated = null;
    }

    public boolean isSimulated() {
        return simulated != null;
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId newZone) {
        return new AdjustableClock(newZone, simulated);
    }

    @Override
    public Instant instant() {
        return simulated != null ? simulated : Instant.now();
    }
}
