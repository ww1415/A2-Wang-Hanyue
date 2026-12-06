import java.util.Comparator;

/**
 * Part 1: A visitor who queues for and takes part in attractions.
 * Implements Comparable so visitors can be ordered naturally by age,
 * and defines equality by ID so the same person is never counted twice.
 */
public class Visitor extends Person implements Comparable<Visitor> {
    private final String ticketType; // Adult / Child

    /**
     * Full constructor.
     *
     * @param id         numeric-only visitor ID
     * @param name       visitor name
     * @param age        visitor age
     * @param ticketType ticket category, e.g. Adult or Child
     */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        this.ticketType = ticketType;
    }

    /**
     * Convenience constructor defaulting the ticket type to Adult.
     *
     * @param id   numeric-only visitor ID
     * @param name visitor name
     * @param age  visitor age
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, "Adult");
    }

    public String getTicketType() {
        return ticketType;
    }

    /**
     * Natural ordering: age first, visitor ID as a tie-breaker.
     */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(this.getAge(), other.getAge());
        return byAge != 0 ? byAge : this.getId().compareTo(other.getId());
    }

    /**
     * Two visitors are the same person when their IDs match.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Visitor visitor = (Visitor) o;
        return getId().equals(visitor.getId());
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    /**
     * A separate two-key ordering used by the visit history:
     * name first, then age for visitors who share a name.
     */
    public static final Comparator<Visitor> NAME_THEN_AGE =
            Comparator.comparing(Visitor::getName).thenComparingInt(Visitor::getAge);

    @Override
    public String toString() {
        return "Visitor{" + super.toString() + ", Ticket:" + ticketType + "}";
    }
}
