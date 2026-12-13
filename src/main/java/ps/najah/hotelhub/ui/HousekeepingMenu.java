package ps.najah.hotelhub.ui;

import ps.najah.hotelhub.app.HotelSystem;

import java.util.Locale;

/** Housekeeping role: see tasks and mark rooms as cleaned. */
public final class HousekeepingMenu extends ConsoleMenu {

    public HousekeepingMenu(ConsoleIO io, HotelSystem system) {
        super(io, "Housekeeping");
        option("1", "My open tasks", () -> print(system.housekeeping().openTasks()));
        option("2", "All tasks", () -> print(system.housekeeping().allTasks()));
        option("3", "Mark room cleaned", () -> io.success(system.housekeeping()
                .markCleaned(io.line("Task id (e.g. T-1): ").toUpperCase(Locale.ROOT)).toString()));
        option("4", "Room statuses", () -> system.rooms().all().forEach(r -> io.println("  " + r)));
    }

    private void print(java.util.List<?> tasks) {
        if (tasks.isEmpty()) {
            io.println("  (no tasks)");
        }
        tasks.forEach(task -> io.println("  " + task));
    }
}
