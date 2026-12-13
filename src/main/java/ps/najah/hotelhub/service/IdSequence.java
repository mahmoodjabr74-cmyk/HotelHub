package ps.najah.hotelhub.service;

/** Generates readable ids such as BK-1001, BK-1002... */
final class IdSequence {
    private final String prefix;
    private int next;

    IdSequence(String prefix, int first) {
        this.prefix = prefix;
        this.next = first;
    }

    String next() {
        return prefix + next++;
    }
}
