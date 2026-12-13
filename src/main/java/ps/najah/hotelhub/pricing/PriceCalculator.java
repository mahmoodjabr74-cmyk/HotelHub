package ps.najah.hotelhub.pricing;

import ps.najah.hotelhub.model.Money;

/** Decorator pattern component: computes the subtotal (room charges + extras) of a stay. */
public interface PriceCalculator {
    Money subtotal();

    /** Readable breakdown, e.g. "Suite x8 nights (1465.00) + Airport pickup (20.00)". */
    String breakdown();
}
