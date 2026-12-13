package ps.najah.hotelhub.exception;

/** A payment provider declined a charge or refund. Never carries SDK types. */
public class PaymentDeclinedException extends HotelException {
    public PaymentDeclinedException(String message) {
        super(message);
    }
}
