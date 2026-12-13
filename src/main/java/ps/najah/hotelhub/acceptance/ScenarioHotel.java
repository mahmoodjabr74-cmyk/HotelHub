package ps.najah.hotelhub.acceptance;

import ps.najah.hotelhub.app.AdjustableClock;
import ps.najah.hotelhub.app.HotelSystem;
import ps.najah.hotelhub.app.HotelSystemFactory;
import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.BookingRequest;
import ps.najah.hotelhub.model.Extra;
import ps.najah.hotelhub.model.Guest;
import ps.najah.hotelhub.model.MembershipLevel;
import ps.najah.hotelhub.model.PaymentProvider;
import ps.najah.hotelhub.pricing.PricingPolicy;

import java.time.LocalDate;

/** A fresh hotel for one scenario, with a controllable "today" and short helper methods. */
final class ScenarioHotel {
    final HotelSystem system;
    final AdjustableClock clock;
    private int guestCounter;

    ScenarioHotel(HotelSystemFactory factory, LocalDate today, PaymentProvider provider) {
        this.clock = AdjustableClock.fixedAt(today);
        this.system = factory.create(clock, provider);
    }

    void today(LocalDate date) {
        clock.setToday(date);
    }

    Guest guest(MembershipLevel level) {
        guestCounter++;
        return system.guests().register("Guest " + guestCounter, "guest" + guestCounter + "@mail.com",
                "059900000" + guestCounter, level);
    }

    Guest guestWithoutPhone(MembershipLevel level) {
        guestCounter++;
        return system.guests().register("Guest " + guestCounter, "guest" + guestCounter + "@mail.com", null, level);
    }

    BookingRequest request(Guest guest, int room, LocalDate checkIn, LocalDate checkOut, Extra... extras) {
        BookingRequest.Builder builder = BookingRequest.builder()
                .guest(guest).room(room).checkIn(checkIn).checkOut(checkOut);
        for (Extra extra : extras) {
            builder.extra(extra);
        }
        return builder.build();
    }

    Booking book(Guest guest, int room, LocalDate checkIn, LocalDate checkOut, Extra... extras) {
        return system.bookings().create(request(guest, room, checkIn, checkOut, extras));
    }

    void usePolicy(String name) {
        PricingPolicy policy = system.pricing().available().stream()
                .filter(p -> p.name().equals(name))
                .findFirst()
                .orElseThrow();
        system.pricing().activate(policy);
    }
}
