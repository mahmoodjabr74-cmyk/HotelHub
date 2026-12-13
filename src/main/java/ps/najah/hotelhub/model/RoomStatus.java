package ps.najah.hotelhub.model;

import ps.najah.hotelhub.exception.InvalidStateTransitionException;
import ps.najah.hotelhub.exception.UndoNotAllowedException;

/**
 * Room status. Every constant decides for itself which transitions it allows, so the rest of
 * the code never branches on the status value.
 */
public enum RoomStatus {
    AVAILABLE {
        @Override
        RoomStatus occupy(int room) {
            return OCCUPIED;
        }
    },
    OCCUPIED {
        @Override
        RoomStatus vacate(int room) {
            return DIRTY;
        }

        @Override
        RoomStatus revertOccupy(int room) {
            return AVAILABLE;
        }
    },
    DIRTY {
        @Override
        RoomStatus occupy(int room) {
            throw new InvalidStateTransitionException(
                    "Room " + room + " is DIRTY and must be cleaned before check-in.");
        }

        @Override
        RoomStatus clean(int room) {
            return AVAILABLE;
        }

        @Override
        RoomStatus revertVacate(int room) {
            return OCCUPIED;
        }
    },
    MAINTENANCE {
        @Override
        public boolean allowsBooking() {
            return false;
        }
    },
    RESERVED_FOR_VIP {
        @Override
        public boolean allowsBooking() {
            return false;
        }
    };

    /** Rooms under maintenance cannot be booked; every other status can take future bookings. */
    public boolean allowsBooking() {
        return true;
    }

    RoomStatus occupy(int room) {
        throw new InvalidStateTransitionException("Room " + room + " is " + this + " and cannot be checked into.");
    }

    RoomStatus vacate(int room) {
        throw new InvalidStateTransitionException("Room " + room + " is " + this + ", so nobody can check out of it.");
    }

    RoomStatus clean(int room) {
        throw new InvalidStateTransitionException("Room " + room + " is " + this + "; only DIRTY rooms can be cleaned.");
    }

    RoomStatus revertOccupy(int room) {
        throw new UndoNotAllowedException("Room " + room + " is " + this + ", so the check-in cannot be undone.");
    }

    RoomStatus revertVacate(int room) {
        throw new UndoNotAllowedException("Room " + room + " is " + this
                + " (it was already cleaned), so the check-out cannot be undone.");
    }
}
