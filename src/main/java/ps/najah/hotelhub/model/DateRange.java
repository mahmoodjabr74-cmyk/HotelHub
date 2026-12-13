package ps.najah.hotelhub.model;

import ps.najah.hotelhub.exception.InvalidDateRangeException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Immutable half-open stay [checkIn, checkOut). Check-out must be after check-in.
 * Because the range is half-open, a stay that starts on another stay's check-out day does not overlap it.
 */
public final class DateRange {
    private final LocalDate checkIn;
    private final LocalDate checkOut;

    public DateRange(LocalDate checkIn, LocalDate checkOut) {
        Objects.requireNonNull(checkIn, "check-in date");
        Objects.requireNonNull(checkOut, "check-out date");
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidDateRangeException(
                    "Check-out (" + checkOut + ") must be after check-in (" + checkIn + ").");
        }
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public LocalDate checkIn() {
        return checkIn;
    }

    public LocalDate checkOut() {
        return checkOut;
    }

    public int nights() {
        return Math.toIntExact(ChronoUnit.DAYS.between(checkIn, checkOut));
    }

    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
    }

    /** Number of nights of this stay that fall inside the given month. */
    public long nightsIn(YearMonth month) {
        LocalDate monthStart = month.atDay(1);
        LocalDate monthEnd = month.plusMonths(1).atDay(1);
        LocalDate from = checkIn.isAfter(monthStart) ? checkIn : monthStart;
        LocalDate to = checkOut.isBefore(monthEnd) ? checkOut : monthEnd;
        return Math.max(0, ChronoUnit.DAYS.between(from, to));
    }

    @Override
    public boolean equals(Object o) {
        return o != null && o.getClass() == getClass()
                && checkIn.equals(((DateRange) o).checkIn)
                && checkOut.equals(((DateRange) o).checkOut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(checkIn, checkOut);
    }

    @Override
    public String toString() {
        return checkIn + " to " + checkOut;
    }
}
