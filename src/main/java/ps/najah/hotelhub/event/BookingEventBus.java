package ps.najah.hotelhub.event;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Observer pattern subject: listeners subscribe to the event types they care about. */
public final class BookingEventBus implements BookingEventPublisher {
    private final Map<BookingEventType, List<BookingEventListener>> listeners = new EnumMap<>(BookingEventType.class);

    public void subscribe(BookingEventListener listener, Set<BookingEventType> types) {
        types.forEach(type -> listeners.computeIfAbsent(type, t -> new ArrayList<>()).add(listener));
    }

    public void subscribeToAll(BookingEventListener listener) {
        subscribe(listener, EnumSet.allOf(BookingEventType.class));
    }

    @Override
    public void publish(BookingEvent event) {
        listeners.getOrDefault(event.type(), List.of()).forEach(listener -> listener.onEvent(event));
    }
}
