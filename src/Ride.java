/**
 * Part 2 / 5: A ride (e.g. roller coaster, merry-go-round).
 * A ride only runs when there is someone to serve and it is not closed
 * for inspection. Rides can be inspected, so they implement Inspectable.
 */
public class Ride extends Attraction implements Inspectable {
    private boolean closedForInspection;
    private String inspectionReport;

    public Ride(String id, String name, int batchSize) {
        super(id, name, batchSize);
    }

    @Override
    protected boolean canRunCycle() {
        return hasWaitingVisitor() && !isClosed();
    }

    @Override
    protected String refuseReason() {
        if (isClosed()) {
            return "the ride is closed for inspection";
        }
        return "the waiting line is empty";
    }

    // ---- Inspectable contract ----

    @Override
    public void closeForInspection() {
        closedForInspection = true;
        inspectionReport = null;
        System.out.println(getName() + " is now CLOSED for inspection.");
    }

    @Override
    public void reopenAfterInspection() {
        closedForInspection = false;
        System.out.println(getName() + " is reopened after inspection.");
    }

    @Override
    public boolean isClosed() {
        return closedForInspection;
    }

    @Override
    public void recordInspectionResult(boolean passed, String inspectorName) {
        inspectionReport = "Inspected by " + inspectorName + ": " + (passed ? "PASS" : "FAIL");
    }

    @Override
    public String getInspectionReport() {
        return inspectionReport == null ? "No inspection recorded." : inspectionReport;
    }
}
