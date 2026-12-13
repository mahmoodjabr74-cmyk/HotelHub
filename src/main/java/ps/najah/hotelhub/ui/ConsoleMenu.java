package ps.najah.hotelhub.ui;

import ps.najah.hotelhub.exception.HotelException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Base class for the role menus: options are registered in a map (no switch on the choice), and every
 * business error is shown to the user instead of crashing the program.
 */
public abstract class ConsoleMenu {
    protected final ConsoleIO io;
    private final String title;
    private final Map<String, MenuItem> items = new LinkedHashMap<>();

    protected ConsoleMenu(ConsoleIO io, String title) {
        this.io = io;
        this.title = title;
    }

    protected final void option(String key, String label, Runnable action) {
        items.put(key, new MenuItem(label, action));
    }

    /** Extra status line shown under the title. */
    protected String status() {
        return "";
    }

    public final void run() {
        while (true) {
            io.println("");
            io.println("=== " + title + " ===");
            String status = status();
            if (!status.isEmpty()) {
                io.println(status);
            }
            items.forEach((key, item) -> io.println(" " + key + ") " + item.label()));
            io.println(" 0) Back");
            String choice = io.line("Choice: ");
            if (choice.equals("0")) {
                return;
            }
            MenuItem item = items.get(choice);
            if (item == null) {
                io.error("Unknown option \"" + choice + "\".");
                continue;
            }
            try {
                item.action().run();
            } catch (HotelException | IllegalArgumentException e) {
                io.error(e.getMessage());
            }
        }
    }

    private record MenuItem(String label, Runnable action) {
    }
}
