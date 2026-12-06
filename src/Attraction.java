import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Part 2 / 3 / 4 / 5: Shared machinery for every attraction.
 * The waiting line, the visit history, the operator link, the batch size
 * and the cycle count live here once, so Ride and Show reuse them.
 * The rule for whether a cycle may run is left to each subclass.
 */
public abstract class Attraction {
    private final String id;
    private final String name;
    private final int batchSize;          // visitors served per cycle
    private Staff operator;               // assigned operator, may be null
    private int cycleCount;                // cycles run so far today

    private final Queue<Visitor> waitingLine = new LinkedList<>();
    private final List<Visitor> history = new ArrayList<>();

    protected Attraction(String id, String name, int batchSize) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("Attraction ID must be numeric: " + id);
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Attraction name cannot be blank.");
        }
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Batch size must be positive: " + batchSize);
        }
        this.id = id;
        this.name = name;
        this.batchSize = batchSize;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public Staff getOperator() {
        return operator;
    }

    public int getCycleCount() {
        return cycleCount;
    }

    /** Restores the cycle count after loading a backup (package-private). */
    void restoreCycleCount(int count) {
        this.cycleCount = Math.max(0, count);
    }

    /** @return a defensive copy of the waiting line, in arrival order. */
    public Queue<Visitor> getWaitingLine() {
        return new LinkedList<>(waitingLine);
    }

    /** @return a defensive copy of the visit history. */
    public List<Visitor> getHistory() {
        return new ArrayList<>(history);
    }

    // ---- Operator link (Part 2) ----

    public String assignOperator(Staff staff) {
        if (staff == null) {
            return "Assign operator failed: staff member cannot be null.";
        }
        this.operator = staff;
        return staff.getName() + " assigned as operator to " + name + ".";
    }

    public String removeOperator() {
        if (operator == null) {
            return "Remove operator failed: " + name + " has no operator.";
        }
        String removed = operator.getName();
        this.operator = null;
        return removed + " removed as operator from " + name + ".";
    }

    // ---- Waiting line (Part 3) ----

    /** Adds a visitor to the back of the line. */
    public String joinLine(Visitor visitor) {
        if (visitor == null) {
            return "Join line failed: visitor cannot be null.";
        }
        waitingLine.offer(visitor);
        return visitor.getName() + " joined the waiting line for " + name + ".";
    }

    /** Removes and returns the visitor at the front of the line. */
    public Visitor serveNext() {
        if (waitingLine.isEmpty()) {
            System.out.println("Serve next failed: " + name + " has an empty waiting line.");
            return null;
        }
        Visitor next = waitingLine.poll();
        System.out.println(next.getName() + " is next to be served at " + name + ".");
        return next;
    }

    /** Prints all waiting visitors in the order they joined. */
    public void displayWaitingLine() {
        System.out.println("Waiting line for " + name + " (" + waitingLine.size() + "):");
        if (waitingLine.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        for (Visitor v : waitingLine) {
            System.out.println("  - " + v);
        }
    }

    // ---- Visit history (Part 4) ----

    /** Records a visitor as having been served. Repeats are allowed. */
    public void recordServed(Visitor visitor) {
        if (visitor != null) {
            history.add(visitor);
        }
    }

    /** @return true if this visitor already appears in the history. */
    public boolean hasVisited(Visitor visitor) {
        return visitor != null && history.contains(visitor);
    }

    public int historyCount() {
        return history.size();
    }

    /** Prints the history in its original served order. */
    public void displayHistory() {
        System.out.println("Visit history for " + name + " (" + history.size() + "):");
        if (history.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        for (Visitor v : history) {
            System.out.println("  - " + v);
        }
    }

    /** @return history sorted by age (Visitor's natural ordering). */
    public List<Visitor> historySortedByAge() {
        List<Visitor> copy = new ArrayList<>(history);
        Collections.sort(copy);
        return copy;
    }

    /** @return history sorted by name, then age for tied names. */
    public List<Visitor> historySortedByNameThenAge() {
        List<Visitor> copy = new ArrayList<>(history);
        copy.sort(Visitor.NAME_THEN_AGE);
        return copy;
    }

    // ---- Operating a cycle (Part 5) ----

    /** Subclass rule: may a cycle run right now? Operator check is shared. */
    protected abstract boolean canRunCycle();

    /** Subclass explanation for why the cycle was refused. */
    protected abstract String refuseReason();

    protected boolean hasWaitingVisitor() {
        return !waitingLine.isEmpty();
    }

    /**
     * Template method shared by all attractions: validate, take a batch
     * from the front of the line, move them into the history, count the cycle.
     */
    public final String runCycle() {
        if (operator == null) {
            return refuse("no operator is assigned");
        }
        if (!canRunCycle()) {
            return refuse(refuseReason());
        }

        int taken = Math.min(batchSize, waitingLine.size());
        List<Visitor> served = new ArrayList<>();
        for (int i = 0; i < taken; i++) {
            Visitor v = waitingLine.poll();
            if (v != null) {
                history.add(v);
                served.add(v);
            }
        }
        cycleCount++;

        if (served.isEmpty()) {
            return "Cycle #" + cycleCount + " ran at " + name + " to an empty house.";
        }
        return "Cycle #" + cycleCount + " completed at " + name + ", served "
                + served.size() + " visitor(s): " + served;
    }

    private String refuse(String reason) {
        return "Refused to run at " + name + ": " + reason + ".";
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{ID:" + id + ", Name:" + name
                + ", Batch:" + batchSize + ", Cycles:" + cycleCount + "}";
    }
}
