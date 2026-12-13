package ps.najah.hotelhub.model;

import ps.najah.hotelhub.exception.InvalidGuestException;

import java.util.regex.Pattern;

/** Immutable phone number: optional leading +, then 7 to 15 digits. */
public final class PhoneNumber {
    private static final Pattern FORMAT = Pattern.compile("^\\+?[0-9]{7,15}$");

    private final String value;

    public PhoneNumber(String value) {
        String compact = value == null ? "" : value.replaceAll("[\\s-]", "");
        if (!FORMAT.matcher(compact).matches()) {
            throw new InvalidGuestException("Invalid phone number: \"" + value + "\"");
        }
        this.value = compact;
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o != null && o.getClass() == getClass() && value.equals(((PhoneNumber) o).value);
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
