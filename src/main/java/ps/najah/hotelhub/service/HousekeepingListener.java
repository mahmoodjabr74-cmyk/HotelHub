package ps.najah.hotelhub.service;

import ps.najah.hotelhub.event.BookingEvent;
import ps.najah.hotelhub.event.BookingEventListener;

/** Observer: informs housekeeping about check-outs (subscribed to CHECKED_OUT only). */
public final class HousekeepingListener implements BookingEventListener {
    private final HousekeepingService housekeeping;

    public HousekeepingListener(HousekeepingService housekeeping) {
        this.housekeeping = housekeeping;
    }

    @Override
    public void onEvent(BookingEvent event) {
        housekeeping.createTaskFor(event.booking());
    }
}
