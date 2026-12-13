package ps.najah.hotelhub.model;

import ps.najah.hotelhub.exception.InvalidGuestException;

import java.util.Objects;
import java.util.Optional;

/** A hotel guest. The phone number is optional; SMS is only sent when it exists. */
public final class Guest {
    private final String id;
    private final String name;
    private final Email email;
    private final PhoneNumber phone;
    private final MembershipLevel membership;

    public Guest(String id, String name, Email email, PhoneNumber phone, MembershipLevel membership) {
        if (name == null || name.isBlank()) {
            throw new InvalidGuestException("Guest name is required.");
        }
        this.id = Objects.requireNonNull(id, "id");
        this.name = name.trim();
        this.email = Objects.requireNonNull(email, "email");
        this.phone = phone;
        this.membership = Objects.requireNonNull(membership, "membership");
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public Email email() {
        return email;
    }

    public Optional<PhoneNumber> phone() {
        return Optional.ofNullable(phone);
    }

    public MembershipLevel membership() {
        return membership;
    }

    @Override
    public String toString() {
        return id + " " + name + " <" + email + "> " + membership
                + phone().map(p -> " tel " + p).orElse(" (no phone)");
    }
}
