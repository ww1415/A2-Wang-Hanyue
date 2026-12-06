/**
 * Part 2: A reusable contract for anything the park's staff can inspect.
 * Implemented by unrelated types (a Ride and a Toilet share no common
 * ancestor), so Java's interface is used to express this shared ability.
 * The contract only covers inspection concerns - nothing specific to
 * running an attraction belongs here.
 */
public interface Inspectable {

    /** Closes the item so it cannot be used while an inspection is underway. */
    void closeForInspection();

    /** Reopens the item once the inspection has finished. */
    void reopenAfterInspection();

    /** @return true if the item is currently closed for inspection. */
    boolean isClosed();

    /**
     * Records the outcome of the most recent inspection.
     *
     * @param passed       true if the inspection passed
     * @param inspectorName name of the staff member who carried it out
     */
    void recordInspectionResult(boolean passed, String inspectorName);

    /** @return a textual report of the recorded inspection result. */
    String getInspectionReport();
}
