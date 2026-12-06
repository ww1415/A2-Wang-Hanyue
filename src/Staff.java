/**
 * Part 1 / Part 2: A member of staff who operates attractions and,
 * where required, carries out inspections on anything Inspectable.
 */
public class Staff extends Person {
    private final String role; // e.g. Operator, Inspector

    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        this.role = role;
    }

    public String getRole() {
        return role;
    }

    /**
     * Runs a full inspection on any Inspectable item: it is closed while
     * the inspection is underway, the result is recorded, then it is reopened.
     *
     * @param item    the thing to inspect
     * @param passed  whether the inspection passed
     * @return a human-readable log message
     */
    public String performInspection(Inspectable item, boolean passed) {
        if (item == null) {
            return "Inspection failed: no item was provided.";
        }
        item.closeForInspection();
        item.recordInspectionResult(passed, this.getName());
        String outcome = passed ? "PASS" : "FAIL";
        String message = "Staff " + getName() + " inspected an item, result: " + outcome + ".";
        item.reopenAfterInspection();
        return message + " Item reopened after the inspection.";
    }

    @Override
    public String toString() {
        return "Staff{" + super.toString() + ", Role:" + role + "}";
    }
}
