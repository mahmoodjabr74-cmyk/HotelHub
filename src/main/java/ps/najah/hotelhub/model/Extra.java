package ps.najah.hotelhub.model;

/** Optional extras a guest can add to a booking. Their prices live in the pricing decorators. */
public enum Extra {
    EXTRA_BED("Extra bed"),
    AIRPORT_PICKUP("Airport pickup"),
    LATE_CHECKOUT("Late checkout");

    private final String label;

    Extra(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
