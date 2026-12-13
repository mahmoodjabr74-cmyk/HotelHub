package ps.najah.hotelhub.repository;

import ps.najah.hotelhub.model.HousekeepingTask;

import java.util.List;
import java.util.Optional;

/** Storage port for housekeeping tasks. */
public interface HousekeepingTaskRepository {
    void save(HousekeepingTask task);

    void delete(String taskId);

    Optional<HousekeepingTask> findById(String id);

    Optional<HousekeepingTask> findOpenByBooking(String bookingId);

    List<HousekeepingTask> findAll();
}
