/**
 * Part 2: A toilet is a park facility, not an attraction. It shares no
 * common ancestor with a Ride, but it can still be inspected, so it
 * implements the same Inspectable contract.
 */
public class Toilet implements Inspectable {
    private final String id;
    private final String location;
    private boolean closedForInspection;
    private String inspectionReport;

    public Toilet(String id, String location) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("Toilet ID must be numeric: " + id);
        }
        this.id = id;
        this.location = location;
    }

    public String getId() {
        return id;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public void closeForInspection() {
        closedForInspection = true;
        inspectionReport = null;
        System.out.println("Toilet at " + location + " is now CLOSED for inspection.");
    }

    @Override
    public void reopenAfterInspection() {
        closedForInspection = false;
        System.out.println("Toilet at " + location + " is reopened after inspection.");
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

    @Override
    public String toString() {
        return "Toilet{ID:" + id + ", Location:" + location + ", Closed:" + closedForInspection + "}";
    }
}
