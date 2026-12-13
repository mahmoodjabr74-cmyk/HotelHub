package ps.najah.hotelhub.model;

import ps.najah.hotelhub.state.BookingState;
import ps.najah.hotelhub.state.PendingState;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.time.LocalDate;

/**
 * A reservation (State pattern context). Every lifecycle action is delegated to the current
 * {@link BookingState}, which validates the action and returns the next state.
 * The state is asked first, so a rejected action never leaves side effects behind
 * (no charge, no refund, no room change).
 */
public final class Booking {
    private final String id;
    private final Guest guest;
    private final Room room;
    private final DateRange stay;
    private final Set<Extra> extras;
    private final String specialRequests;
    private final PriceQuote price;
    private BookingState state = PendingState.INSTANCE;
    private PaymentReceipt payment;
    private RefundRecord refund;

    public Booking(String id, BookingRequest request, Room room, PriceQuote price) {
        this.id = Objects.requireNonNull(id, "id");
        this.room = Objects.requireNonNull(room, "room");
        if (room.number() != request.roomNumber()) {
            throw new IllegalArgumentException("Room does not match the request.");
        }
        this.guest = request.guest();
        this.stay = request.stay();
        this.extras = request.extras();
        this.specialRequests = request.specialRequests();
        this.price = Objects.requireNonNull(price, "price");
    }

    // ----- lifecycle (delegated to the State objects) -----

    public void confirmPayment(Supplier<PaymentReceipt> charge) {
        BookingState next = state.confirmPayment(this);
        PaymentReceipt receipt = charge.get();
        payment = receipt;
        state = next;
    }

    public void checkIn(LocalDate today) {
        BookingState next = state.checkIn(this, today);
        room.occupy();
        state = next;
    }

    public void checkOut() {
        BookingState next = state.checkOut(this);
        room.vacate();
        state = next;
    }

    /** Cancels; the refunder is only asked when the state allows the cancellation. */
    public void cancel(Function<Booking, Optional<RefundRecord>> refunder) {
        BookingState next = state.cancel(this);
        refund = refunder.apply(this).orElse(null);
        state = next;
    }

    public void markNoShow(LocalDate today) {
        state = state.markNoShow(this, today);
    }

    public void undoCheckIn() {
        BookingState next = state.undoCheckIn(this);
        room.revertOccupy();
        state = next;
    }

    public void undoCheckOut() {
        BookingState next = state.undoCheckOut(this);
        room.revertVacate();
        state = next;
    }

    public void undoCancel() {
        BookingState next = state.undoCancel(this);
        refund = null;
        state = next;
    }

    public void ensureRemovable() {
        state.ensureRemovable(this);
    }

    // ----- queries -----

    public boolean reservesRoom() {
        return state.reservesRoom();
    }

    public boolean occupiesRoomNights() {
        return state.occupiesRoomNights();
    }

    /** Money the hotel earned from this booking before refunds (decided by the state). */
    public Money earnedRevenue() {
        return state.earnedRevenue(this);
    }

    public Money refundedAmount() {
        return refund().map(RefundRecord::amount).orElse(Money.ZERO);
    }

    public String id() {
        return id;
    }

    public Guest guest() {
        return guest;
    }

    public Room room() {
        return room;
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

    public PriceQuote price() {
        return price;
    }

    public Money total() {
        return price.total();
    }

    public BookingStatus status() {
        return state.status();
    }

    public Optional<PaymentReceipt> payment() {
        return Optional.ofNullable(payment);
    }

    public Optional<RefundRecord> refund() {
        return Optional.ofNullable(refund);
    }

    @Override
    public String toString() {
        return id + " | " + guest.name() + " | room " + room.number() + " (" + room.typeName() + ") | "
                + stay + " | " + stay.nights() + " nights | total " + total() + " | " + status();
    }
}
