package ps.najah.hotelhub.factory;

import ps.najah.hotelhub.exception.RoomConfigurationException;
import ps.najah.hotelhub.model.Room;
import ps.najah.hotelhub.model.RoomStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Reads rooms.txt (TYPE;NUMBER[;STATUS]) and delegates creation to the registered factories.
 * It never names a concrete room type, so new types do not change this class.
 */
public final class RoomLoader {
    private final Map<String, RoomFactory> factoriesByCode = new HashMap<>();

    public RoomLoader(List<RoomFactory> factories) {
        factories.forEach(f -> factoriesByCode.put(f.typeCode().toUpperCase(Locale.ROOT), f));
    }

    public List<Room> load(Path file) {
        try {
            return parse(Files.readAllLines(file));
        } catch (IOException e) {
            throw new RoomConfigurationException("Cannot read room file " + file + ": " + e.getMessage(), e);
        }
    }

    public List<Room> parse(List<String> lines) {
        List<Room> rooms = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            rooms.add(parseLine(line, i + 1));
        }
        return rooms;
    }

    private Room parseLine(String line, int lineNumber) {
        String[] parts = line.split(";");
        if (parts.length < 2 || parts.length > 3) {
            throw new RoomConfigurationException("Line " + lineNumber + ": expected TYPE;NUMBER[;STATUS] but got \"" + line + "\"");
        }
        RoomFactory factory = factoriesByCode.get(parts[0].trim().toUpperCase(Locale.ROOT));
        if (factory == null) {
            throw new RoomConfigurationException("Line " + lineNumber + ": unknown room type \"" + parts[0].trim() + "\"");
        }
        try {
            int number = Integer.parseInt(parts[1].trim());
            RoomStatus status = parts.length == 3
                    ? RoomStatus.valueOf(parts[2].trim().toUpperCase(Locale.ROOT))
                    : RoomStatus.AVAILABLE;
            return factory.create(number, status);
        } catch (IllegalArgumentException e) {
            throw new RoomConfigurationException("Line " + lineNumber + ": " + e.getMessage(), e);
        }
    }
}
