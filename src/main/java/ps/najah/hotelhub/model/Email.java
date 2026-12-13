package ps.najah.hotelhub.model;

import ps.najah.hotelhub.exception.InvalidEmailException;

import java.util.Locale;
import java.util.regex.Pattern;

/** Immutable, validated e-mail address. */
public final class Email {
    private static final Pattern FORMAT = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final String value;

    public Email(String value) {
        String trimmed = value == null ? "" : value.trim();
        if (!FORMAT.matcher(trimmed).matches()) {
            throw new InvalidEmailException("Invalid email: \"" + value + "\"");
        }
        this.value = trimmed.toLowerCase(Locale.ROOT);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o != null && o.getClass() == getClass() && value.equals(((Email) o).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
