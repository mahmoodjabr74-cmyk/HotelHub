package ps.najah.hotelhub.service;

import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.MonthlyReport;
import ps.najah.hotelhub.model.Money;
import ps.najah.hotelhub.repository.BookingRepository;
import ps.najah.hotelhub.repository.RoomRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Monthly occupancy and revenue.
 * Occupancy = booked room-nights in the month / (rooms x days in month).
 * Revenue = totals of CONFIRMED, CHECKED_IN, CHECKED_OUT bookings (plus money kept from paid
 * cancellations and no-shows) checking in this month, minus the refunds paid for them.
 */
public final class ReportService {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final List<ReportExporter> exporters;

    public ReportService(BookingRepository bookings, RoomRepository rooms, List<ReportExporter> exporters) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.exporters = List.copyOf(exporters);
    }

    public MonthlyReport calculate(YearMonth month) {
        List<Booking> all = bookings.findAll();
        long capacity = (long) rooms.findAll().size() * month.lengthOfMonth();
        long booked = all.stream()
                .filter(Booking::occupiesRoomNights)
                .mapToLong(b -> b.stay().nightsIn(month))
                .sum();
        BigDecimal occupancy = capacity == 0 ? BigDecimal.ZERO.setScale(2)
                : BigDecimal.valueOf(booked).multiply(HUNDRED).divide(BigDecimal.valueOf(capacity), 2, RoundingMode.HALF_UP);
        List<Booking> checkingIn = all.stream()
                .filter(b -> YearMonth.from(b.stay().checkIn()).equals(month))
                .collect(Collectors.toList());
        Money gross = checkingIn.stream().map(Booking::earnedRevenue).reduce(Money.ZERO, Money::plus);
        Money refunds = checkingIn.stream().map(Booking::refundedAmount).reduce(Money.ZERO, Money::plus);
        return new MonthlyReport(month, booked, capacity, occupancy, gross, refunds, gross.minus(refunds));
    }

    /** Calculates the report and sends it to every exporter; returns where it was exported. */
    public List<String> generate(YearMonth month) {
        MonthlyReport report = calculate(month);
        return exporters.stream().map(exporter -> exporter.export(report)).collect(Collectors.toUnmodifiableList());
    }
}
