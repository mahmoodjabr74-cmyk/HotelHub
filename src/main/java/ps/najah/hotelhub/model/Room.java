package ps.najah.hotelhub.model;

import ps.najah.hotelhub.exception.RoomNotAvailableException;

/**
 * A hotel room. Each subclass knows its own charges, so pricing never asks "which type is this?".
 * The status changes only through the intention-revealing methods below.
 */
public abstract class Room {
    private final int number;
    private RoomStatus status;

    protected Room(int number, RoomStatus status) {
        if (number <= 0) {
            throw new IllegalArgumentException("Room number must be positive: " + number);
        }
        this.number = number;
        this.status = status;
    }

    public int number() {
        return number;
    }

    public RoomStatus status() {
        return status;
    }

    /** Human readable type, e.g. "Suite". */
    public abstract String typeName();

    /** Room charges for a stay: nightly rate plus included services (breakfast, butler, basket...). */
    public abstract Money chargesFor(int nights);

    public void ensureBookable() {
        if (!status.allowsBooking()) {
            throw new RoomNotAvailableException("Room " + number + " is under " + status + " and cannot be booked.");
        }
    }

    public void occupy() {
        status = status.occupy(number);
    }

    public void vacate() {
        status = status.vacate(number);
    }

    public void clean() {
        status = status.clean(number);
    }

    public void revertOccupy() {
        status = status.revertOccupy(number);
    }

    public void revertVacate() {
        status = status.revertVacate(number);
    }

    @Override
    public String toString() {
        return "Room " + number + " (" + typeName() + ", " + status + ")";
    }
}
