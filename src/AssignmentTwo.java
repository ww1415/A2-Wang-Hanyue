import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Assessment 2: Theme park attraction and visitor management system.
 * The main method independently demonstrates the eight parts of the brief,
 * each in its own commented section. There is no UI: all activity is
 * reported through console log messages.
 */
public class AssignmentTwo {

    public static void main(String[] args) throws Exception {

        // ============================================================
        // Part 1: Modelling the park's people
        // ============================================================
        System.out.println("\n========== Part 1: Staff and Visitors ==========");

        Staff tom = new Staff("101", "Tom Carter", 34, "Operator");
        Staff lily = new Staff("102", "Lily Chen", 28, "Inspector");
        System.out.println(tom);
        System.out.println(lily);

        Visitor v1 = new Visitor("2001", "Alice Young", 10, "Child");
        Visitor v2 = new Visitor("2002", "Bob Green", 25);            // default ticket Adult
        Visitor v3 = new Visitor("2003", "Cara Black", 7, "Child");
        Visitor v4 = new Visitor("2004", "David Wu", 40, "Adult");
        List<Visitor> people = new ArrayList<>(Arrays.asList(v1, v2, v3, v4));
        for (Visitor v : people) {
            System.out.println(v);
        }

        // Visitors can be ordered by age (natural ordering from Comparable).
        Collections.sort(people);
        System.out.println("\nVisitors ordered by age:");
        for (Visitor v : people) {
            System.out.println("  " + v.getAge() + " - " + v.getName());
        }

        // Equality: two objects with the same ID refer to the same person.
        Visitor duplicate = new Visitor("2002", "Bob Green", 25);
        System.out.println("\n" + v2 + " equals " + duplicate + " ? " + v2.equals(duplicate));

        // ============================================================
        // Part 2: Modelling the park's attractions and inspection
        // ============================================================
        System.out.println("\n========== Part 2: Attractions and Inspection ==========");

        {
            Ride rollerCoaster = new Ride("3001", "Twister Coaster", 2);
            Show theatre = new Show("3002", "Sunset Stage Show", 3);
            Toilet toilet = new Toilet("4001", "Near Main Gate");

            System.out.println(rollerCoaster);
            System.out.println(theatre);
            System.out.println(toilet);

            // Assign and remove an operator.
            System.out.println(rollerCoaster.assignOperator(tom));
            System.out.println(rollerCoaster.removeOperator());
            System.out.println(rollerCoaster.assignOperator(tom));

            // Inspect a ride: closed while underway, then reopened.
            System.out.println("\nBefore ride inspection, closed? " + rollerCoaster.isClosed());
            System.out.println(lily.performInspection(rollerCoaster, true));
            System.out.println("Ride inspection report: " + rollerCoaster.getInspectionReport());
            System.out.println("After inspection, closed? " + rollerCoaster.isClosed());

            // A toilet is inspected through the same shared Inspectable contract.
            System.out.println("\nBefore toilet inspection, closed? " + toilet.isClosed());
            System.out.println(lily.performInspection(toilet, false));
            System.out.println("Toilet inspection report: " + toilet.getInspectionReport());
            System.out.println("After inspection, closed? " + toilet.isClosed());
        }

        // ============================================================
        // Part 3: The waiting line
        // ============================================================
        System.out.println("\n========== Part 3: Waiting Line ==========");

        Ride ride3 = new Ride("3003", "Race Cars", 2);
        ride3.assignOperator(tom);
        ride3.joinLine(v1);
        ride3.joinLine(v2);
        ride3.joinLine(v3);
        ride3.displayWaitingLine();

        System.out.println("\nServing the next visitor:");
        ride3.serveNext();
        ride3.displayWaitingLine();

        // ============================================================
        // Part 4: The visit history
        // ============================================================
        System.out.println("\n========== Part 4: Visit History ==========");

        Ride ride4 = new Ride("3004", "Sky Wheel", 4);
        ride4.recordServed(v1);
        ride4.recordServed(v4);
        ride4.recordServed(v1); // same visitor served again - kept in history
        ride4.recordServed(v2);

        System.out.println("Has " + v3.getName() + " visited? " + ride4.hasVisited(v3));
        System.out.println("Has " + v1.getName() + " visited? " + ride4.hasVisited(v1));
        System.out.println("History count: " + ride4.historyCount());
        ride4.displayHistory();

        System.out.println("\nHistory sorted by age:");
        for (Visitor v : ride4.historySortedByAge()) {
            System.out.println("  " + v.getAge() + " - " + v.getName());
        }
        System.out.println("\nHistory sorted by name, then age:");
        for (Visitor v : ride4.historySortedByNameThenAge()) {
            System.out.println("  " + v.getName() + " (" + v.getAge() + ")");
        }

        // ============================================================
        // Part 5: Operating an attraction
        // ============================================================
        System.out.println("\n========== Part 5: Operating Cycles ==========");

        // Ride that runs successfully.
        Ride logFlume = new Ride("3005", "Log Flume", 2);
        logFlume.assignOperator(tom);
        logFlume.joinLine(v1);
        logFlume.joinLine(v2);
        logFlume.joinLine(v3);
        System.out.println("Cycles before: " + logFlume.getCycleCount());
        System.out.println(logFlume.runCycle());
        System.out.println("Cycles after: " + logFlume.getCycleCount());
        logFlume.displayWaitingLine();
        logFlume.displayHistory();

        // Ride with no operator: refused.
        Ride unstaffed = new Ride("3006", "Ghost Train", 2);
        System.out.println("\n" + unstaffed.runCycle());

        // Ride with an operator but an empty queue: refused.
        Ride emptyRide = new Ride("3007", "Bumper Cars", 2);
        emptyRide.assignOperator(tom);
        System.out.println(emptyRide.runCycle());

        // Ride closed for inspection: refused.
        Ride closedRide = new Ride("3008", "Haunted Mansion", 2);
        closedRide.assignOperator(tom);
        closedRide.joinLine(v4);
        closedRide.closeForInspection();
        System.out.println(closedRide.runCycle());
        closedRide.reopenAfterInspection();

        // Show proceeds even to an empty house.
        Show emptyShow = new Show("3009", "Night Revue", 3);
        emptyShow.assignOperator(lily);
        System.out.println("\nCycles before show: " + emptyShow.getCycleCount());
        System.out.println(emptyShow.runCycle());
        System.out.println("Cycles after show: " + emptyShow.getCycleCount());

        // ============================================================
        // Part 6: Managing the park
        // ============================================================
        System.out.println("\n========== Part 6: Park Management ==========");

        Park park = new Park();
        System.out.println(park.register(logFlume));
        System.out.println(park.register(emptyShow));
        System.out.println(park.register(ride4));

        Attraction lookedUp = park.findById("3005");
        System.out.println("\nLooked up ID 3005 -> " + (lookedUp == null ? "not found" : lookedUp.getName()));
        System.out.println("Looked up ID 9999 -> " + (park.findById("9999") == null ? "not found" : "found"));

        System.out.println("\nSeats served per attraction:");
        for (Attraction a : park.allAttractions()) {
            System.out.println("  " + a.getName() + ": " + park.seatsServed(a) + " seats");
        }
        System.out.println("Distinct visitors across the park: " + park.distinctVisitors());

        // ============================================================
        // Part 7: Backing up and restoring the park
        // ============================================================
        System.out.println("\n========== Part 7: Backup and Restore ==========");

        Park sourcePark = new Park();
        Ride backupRide = new Ride("3101", "Backup Coaster", 2);
        Show backupShow = new Show("3102", "Backup Show", 3);
        backupRide.assignOperator(tom);
        backupShow.assignOperator(lily);
        backupRide.joinLine(v1);
        backupRide.joinLine(v2);
        backupRide.recordServed(v4);
        backupShow.recordServed(v1);
        sourcePark.register(backupRide);
        sourcePark.register(backupShow);

        String backupFile = "D:/tmp/park_backup.txt";
        System.out.println(ParkBackup.save(sourcePark, backupFile));

        Park restored = ParkBackup.load(backupFile);
        System.out.println("\nRestored park contents:");
        for (Attraction a : restored.allAttractions()) {
            System.out.println("  " + a + " | operator: "
                    + (a.getOperator() == null ? "none" : a.getOperator().getName())
                    + " | waiting: " + a.getWaitingLine().size()
                    + " | served: " + a.historyCount());
        }

        // Detail check: compare operator, queue and history between source and restored.
        System.out.println("\nDetail check: source vs restored");
        for (Attraction src : sourcePark.allAttractions()) {
            Attraction dst = restored.findById(src.getId());
            String srcOp = src.getOperator() == null ? "-" : src.getOperator().getId();
            String dstOp = dst.getOperator() == null ? "-" : dst.getOperator().getId();
            boolean opMatch = srcOp.equals(dstOp);
            boolean waitMatch = waitingIds(src).equals(waitingIds(dst));
            boolean histMatch = historyIds(src).equals(historyIds(dst));
            System.out.println("  " + src.getName()
                    + " | operator match: " + opMatch
                    + " | waiting match: " + waitMatch + " " + waitingIds(dst)
                    + " | history match: " + histMatch + " " + historyIds(dst));
        }

        // Missing file: handled gracefully, no crash.
        System.out.println("\n-- Trying a missing file --");
        Park missing = ParkBackup.load("D:/tmp/no_such_file.txt");
        System.out.println("Attractions loaded from missing file: " + missing.allAttractions().size());

        // Corrupted file: bad line is skipped, rest still loads.
        String corruptFile = "D:/tmp/corrupt_backup.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(corruptFile))) {
            writer.write("This is not a valid record");
            writer.newLine();
            writer.write("ATTR,SHOW,3201,Broken Show,two,1"); // malformed batch size
            writer.newLine();
            writer.write("ATTR,SHOW,3202,Valid Show,3,1,-,-,-,-");
            writer.newLine();
        }
        System.out.println("\n-- Trying a corrupted file --");
        Park corrupt = ParkBackup.load(corruptFile);
        System.out.println("Attractions loaded despite corruption: " + corrupt.allAttractions().size());

        // ============================================================
        // Part 8: Running the park concurrently
        // ============================================================
        System.out.println("\n========== Part 8: Concurrent Operation ==========");

        Park concurrencyPark = new Park();
        Ride concurrentRide = new Ride("3301", "Concurrent Coaster", 2);
        Show concurrentShow = new Show("3302", "Concurrent Show", 3);
        concurrentRide.assignOperator(tom);
        concurrentShow.assignOperator(lily);
        concurrentRide.joinLine(v1);
        concurrentRide.joinLine(v2);
        concurrentRide.joinLine(v3);
        concurrentShow.joinLine(v4);
        concurrencyPark.register(concurrentRide);
        concurrencyPark.register(concurrentShow);

        // Single park-wide total, updated atomically by every attraction.
        AtomicInteger totalServed = new AtomicInteger(0);
        ExecutorService pool = Executors.newFixedThreadPool(2);

        for (Attraction attraction : concurrencyPark.allAttractions()) {
            pool.submit(() -> {
                for (int cycle = 0; cycle < 3; cycle++) {
                    int before = attraction.historyCount();
                    String message = attraction.runCycle();
                    System.out.println("[" + Thread.currentThread().getName() + "] " + message);
                    totalServed.addAndGet(attraction.historyCount() - before);
                }
            });
        }

        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);

        System.out.println("\nPark-wide total visitors served: " + totalServed.get());
        System.out.println("Distinct visitors recorded: " + concurrencyPark.distinctVisitors());
    }

    private static String waitingIds(Attraction attraction) {
        List<String> ids = new ArrayList<>();
        for (Visitor v : attraction.getWaitingLine()) {
            ids.add(v.getId());
        }
        return ids.toString();
    }

    private static String historyIds(Attraction attraction) {
        List<String> ids = new ArrayList<>();
        for (Visitor v : attraction.getHistory()) {
            ids.add(v.getId());
        }
        return ids.toString();
    }
}
