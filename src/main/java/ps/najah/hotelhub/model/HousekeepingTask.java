package ps.najah.hotelhub.model;

import java.time.LocalDate;
import java.util.Objects;

/** A room that must be cleaned after a check-out. */
public final class HousekeepingTask {
    private final String id;
    private final int roomNumber;
    private final String bookingId;
    private final LocalDate createdOn;
    private boolean completed;

    public HousekeepingTask(String id, int roomNumber, String bookingId, LocalDate createdOn) {
        this.id = Objects.requireNonNull(id, "id");
        this.roomNumber = roomNumber;
        this.bookingId = Objects.requireNonNull(bookingId, "bookingId");
        this.createdOn = Objects.requireNonNull(createdOn, "createdOn");
    }

    public String id() {
        return id;
    }

    public int roomNumber() {
        return roomNumber;
    }

    public String bookingId() {
        return bookingId;
    }

    public LocalDate createdOn() {
        return createdOn;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void complete() {
        completed = true;
    }

    @Override
    public String toString() {
        return id + ": clean room " + roomNumber + " (booking " + bookingId + ", " + createdOn + ")"
                + (completed ? " - DONE" : " - OPEN");
    }
}
