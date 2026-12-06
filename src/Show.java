/**
 * Part 2 / 5: A show (e.g. live performance).
 * A show runs whenever it has an operator, whether or not anyone is
 * waiting - a performance goes ahead even to an empty house.
 * Shows cannot be inspected, so they do not implement Inspectable.
 */
public class Show extends Attraction {

    public Show(String id, String name, int batchSize) {
        super(id, name, batchSize);
    }

    @Override
    protected boolean canRunCycle() {
        // The queue does not matter: the show proceeds regardless.
        return true;
    }

    @Override
    protected String refuseReason() {
        return "a show always runs once it has an operator";
    }
}
