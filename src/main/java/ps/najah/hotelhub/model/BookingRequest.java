package ps.najah.hotelhub.model;

import ps.najah.hotelhub.exception.InvalidBookingException;

import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable description of what a guest asks for. Created only through {@link Builder}
 * (Builder pattern), because a booking has several required fields and many optional extras.
 */
public final class BookingRequest {
    private final Guest guest;
    private final int roomNumber;
    private final DateRange stay;
    private final Set<Extra> extras;
    private final String specialRequests;

    private BookingRequest(Builder builder, DateRange stay) {
        this.guest = builder.guest;
        this.roomNumber = builder.roomNumber;
        this.stay = stay;
        this.extras = Collections.unmodifiableSet(builder.extras.isEmpty()
                ? EnumSet.noneOf(Extra.class) : EnumSet.copyOf(builder.extras));
        this.specialRequests = builder.specialRequests;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Guest guest() {
        return guest;
    }

    public int roomNumber() {
        return roomNumber;
    }

    public DateRange stay() {
        return stay;
    }

    public Set<Extra> extras() {
        return extras;
    }

    public String specialRequests() {
        return specialRequests;
    }

    /** Builder: required parts are checked in {@link #build()}, extras are optional and combinable. */
    public static final class Builder {
        private Guest guest;
        private int roomNumber;
        private LocalDate checkIn;
        private LocalDate checkOut;
        private final Set<Extra> extras = EnumSet.noneOf(Extra.class);
        private String specialRequests = "";

        private Builder() {
        }

        public Builder guest(Guest guest) {
            this.guest = guest;
            return this;
        }

        public Builder room(int roomNumber) {
            this.roomNumber = roomNumber;
            return this;
        }

        public Builder checkIn(LocalDate checkIn) {
            this.checkIn = checkIn;
            return this;
        }

        public Builder checkOut(LocalDate checkOut) {
            this.checkOut = checkOut;
            return this;
        }

        public Builder extra(Extra extra) {
            extras.add(Objects.requireNonNull(extra, "extra"));
            return this;
        }

        public Builder extraBed() {
            return extra(Extra.EXTRA_BED);
        }

        public Builder airportPickup() {
            return extra(Extra.AIRPORT_PICKUP);
        }

        public Builder lateCheckout() {
            return extra(Extra.LATE_CHECKOUT);
        }

        public Builder specialRequests(String text) {
            this.specialRequests = text == null ? "" : text.trim();
            return this;
        }

        /** Validates the required fields and the date rule, then creates the request. */
        public BookingRequest build() {
            if (guest == null) {
                throw new InvalidBookingException("A booking needs a guest.");
            }
            if (roomNumber <= 0) {
                throw new InvalidBookingException("A booking needs a room number.");
            }
            if (checkIn == null || checkOut == null) {
                throw new InvalidBookingException("A booking needs check-in and check-out dates.");
            }
            return new BookingRequest(this, new DateRange(checkIn, checkOut));
        }
    }
}
