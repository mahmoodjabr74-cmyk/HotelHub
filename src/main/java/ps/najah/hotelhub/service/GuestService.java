package ps.najah.hotelhub.service;

import ps.najah.hotelhub.exception.NotFoundException;
import ps.najah.hotelhub.model.Email;
import ps.najah.hotelhub.model.Guest;
import ps.najah.hotelhub.model.MembershipLevel;
import ps.najah.hotelhub.model.PhoneNumber;
import ps.najah.hotelhub.repository.GuestRepository;

import java.util.List;

/** Registers and finds guests. */
public final class GuestService {
    private final GuestRepository guests;
    private final IdSequence ids = new IdSequence("G-", 1);

    public GuestService(GuestRepository guests) {
        this.guests = guests;
    }

    /** @param phone may be null or blank: the guest then gets e-mail only. */
    public Guest register(String name, String email, String phone, MembershipLevel level) {
        Email validEmail = new Email(email);
        PhoneNumber validPhone = phone == null || phone.isBlank() ? null : new PhoneNumber(phone);
        Guest guest = new Guest(ids.next(), name, validEmail, validPhone, level);
        guests.save(guest);
        return guest;
    }

    public Guest find(String id) {
        return guests.findById(id).orElseThrow(() -> new NotFoundException("No guest with id " + id));
    }

    public List<Guest> all() {
        return guests.findAll();
    }
}
