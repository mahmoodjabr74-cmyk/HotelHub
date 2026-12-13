package ps.najah.hotelhub.service;

import ps.najah.hotelhub.exception.InvalidStateTransitionException;
import ps.najah.hotelhub.exception.NotFoundException;
import ps.najah.hotelhub.model.Booking;
import ps.najah.hotelhub.model.HousekeepingTask;
import ps.najah.hotelhub.model.Room;
import ps.najah.hotelhub.repository.HousekeepingTaskRepository;
import ps.najah.hotelhub.repository.RoomRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/** Cleaning tasks: created after check-out, completed by housekeeping staff. */
public final class HousekeepingService {
    private final HousekeepingTaskRepository tasks;
    private final RoomRepository rooms;
    private final AuditLog auditLog;
    private final Clock clock;
    private final IdSequence ids = new IdSequence("T-", 1);

    public HousekeepingService(HousekeepingTaskRepository tasks, RoomRepository rooms, AuditLog auditLog, Clock clock) {
        this.tasks = tasks;
        this.rooms = rooms;
        this.auditLog = auditLog;
        this.clock = clock;
    }

    public HousekeepingTask createTaskFor(Booking booking) {
        HousekeepingTask task = new HousekeepingTask(ids.next(), booking.room().number(), booking.id(), LocalDate.now(clock));
        tasks.save(task);
        auditLog.record("HOUSEKEEPING", "Task " + task.id() + " created: clean room " + task.roomNumber());
        return task;
    }

    public List<HousekeepingTask> openTasks() {
        return tasks.findAll().stream().filter(t -> !t.isCompleted()).collect(Collectors.toUnmodifiableList());
    }

    public List<HousekeepingTask> allTasks() {
        return tasks.findAll();
    }

    /** Room DIRTY -> AVAILABLE and the task is completed. */
    public HousekeepingTask markCleaned(String taskId) {
        HousekeepingTask task = tasks.findById(taskId).orElseThrow(() -> new NotFoundException("No task with id " + taskId));
        if (task.isCompleted()) {
            throw new InvalidStateTransitionException("Task " + taskId + " is already completed.");
        }
        Room room = rooms.findByNumber(task.roomNumber())
                .orElseThrow(() -> new NotFoundException("No room number " + task.roomNumber()));
        room.clean();
        task.complete();
        auditLog.record("HOUSEKEEPING", "Task " + task.id() + " completed: room " + room.number() + " is AVAILABLE");
        return task;
    }

    public void removeOpenTaskFor(String bookingId) {
        tasks.findOpenByBooking(bookingId).ifPresent(task -> {
            tasks.delete(task.id());
            auditLog.record("HOUSEKEEPING", "Task " + task.id() + " removed (check-out undone)");
        });
    }

    public boolean hasOpenTaskFor(String bookingId) {
        return tasks.findOpenByBooking(bookingId).isPresent();
    }
}
