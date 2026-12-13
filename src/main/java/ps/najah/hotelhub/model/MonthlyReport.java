package ps.najah.hotelhub.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Objects;

/** Occupancy and revenue for one calendar month. */
public record MonthlyReport(YearMonth month, long bookedRoomNights, long availableRoomNights,
                            BigDecimal occupancyPercent, Money grossRevenue, Money refunds, Money revenue) {
    public MonthlyReport {
        Objects.requireNonNull(month, "month");
        Objects.requireNonNull(occupancyPercent, "occupancyPercent");
        Objects.requireNonNull(grossRevenue, "grossRevenue");
        Objects.requireNonNull(refunds, "refunds");
        Objects.requireNonNull(revenue, "revenue");
    }

    public String toText() {
        return "HotelHub monthly report - " + month + System.lineSeparator()
                + "Occupancy : " + occupancyPercent.toPlainString() + "% (" + bookedRoomNights + " of "
                + availableRoomNights + " room-nights)" + System.lineSeparator()
                + "Bookings  : " + grossRevenue + System.lineSeparator()
                + "Refunds   : " + refunds + System.lineSeparator()
                + "Revenue   : " + revenue + System.lineSeparator();
    }
}
