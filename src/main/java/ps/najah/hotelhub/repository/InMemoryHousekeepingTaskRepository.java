package ps.najah.hotelhub.repository;

import ps.najah.hotelhub.model.HousekeepingTask;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** In-memory housekeeping tasks. */
public final class InMemoryHousekeepingTaskRepository implements HousekeepingTaskRepository {
    private final Map<String, HousekeepingTask> tasks = new LinkedHashMap<>();

    @Override
    public void save(HousekeepingTask task) {
        tasks.put(task.id(), task);
    }

    @Override
    public void delete(String taskId) {
        tasks.remove(taskId);
    }

    @Override
    public Optional<HousekeepingTask> findById(String id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public Optional<HousekeepingTask> findOpenByBooking(String bookingId) {
        return tasks.values().stream()
                .filter(task -> task.bookingId().equals(bookingId) && !task.isCompleted())
                .findFirst();
    }

    @Override
    public List<HousekeepingTask> findAll() {
        return List.copyOf(tasks.values());
    }
}
