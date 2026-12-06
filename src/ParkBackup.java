import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Part 7: Backs the park up to a plain text file and restores it on restart.
 * One record per line, values separated by commas. Missing files, read
 * errors and malformed lines are reported and skipped - a single bad line
 * does not lose the rest of the park. Resources are closed automatically
 * with try-with-resources.
 */
public class ParkBackup {

    /**
     * Writes all attractions, their operators, waiting lines and histories.
     *
     * @return a log message describing success or the failure
     */
    public static String save(Park park, String filename) {
        if (park == null) {
            return "Backup failed: park is null.";
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (Attraction attraction : park.getAttractions().values()) {
                Staff op = attraction.getOperator();
                writer.write("ATTR," + typeOf(attraction) + "," + attraction.getId()
                        + "," + attraction.getName() + "," + attraction.getBatchSize()
                        + "," + attraction.getCycleCount() + "," + staffField(op));
                writer.newLine();

                for (Visitor v : attraction.getWaitingLine()) {
                    writeVisitor(writer, "WAIT", attraction.getId(), v);
                }
                for (Visitor v : attraction.getHistory()) {
                    writeVisitor(writer, "HIST", attraction.getId(), v);
                }
            }
            return "Backup saved to " + filename + ".";
        } catch (IOException e) {
            return "Backup failed: could not write file (" + e.getMessage() + ").";
        }
    }

    /**
     * Loads a park from the backup file. A missing or unreadable file
     * returns an empty park with a clear message instead of crashing.
     */
    public static Park load(String filename) {
        Park park = new Park();
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("Restore failed: backup file not found (" + filename + ").");
            return park;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                try {
                    parseLine(park, parts);
                } catch (Exception ex) {
                    System.out.println("Skipping malformed line " + lineNumber + ": " + line);
                }
            }
            System.out.println("Restore completed from " + filename + ".");
        } catch (IOException e) {
            System.out.println("Restore failed: read error (" + e.getMessage() + ").");
        }
        return park;
    }

    private static void parseLine(Park park, String[] parts) {
        if (parts.length == 0) {
            return;
        }
        switch (parts[0]) {
            case "ATTR":
                parseAttraction(park, parts);
                break;
            case "WAIT":
                parseVisitor(park, parts, true);
                break;
            case "HIST":
                parseVisitor(park, parts, false);
                break;
            default:
                System.out.println("Unknown record type: " + parts[0]);
        }
    }

    private static void parseAttraction(Park park, String[] p) {
        // ATTR,type,id,name,batchSize,cycleCount,staffId,staffName,staffAge,staffRole
        if (p.length < 10) {
            throw new IllegalArgumentException("not enough attraction fields");
        }
        String kind = p[1];
        String id = p[2];
        String name = p[3];
        int batchSize = Integer.parseInt(p[4]);
        int cycleCount = Integer.parseInt(p[5]);

        Attraction attraction;
        if (kind.equals("RIDE")) {
            attraction = new Ride(id, name, batchSize);
        } else if (kind.equals("SHOW")) {
            attraction = new Show(id, name, batchSize);
        } else {
            throw new IllegalArgumentException("unknown attraction type: " + kind);
        }
        attraction.restoreCycleCount(cycleCount);
        park.register(attraction);

        if (!p[6].equals("-")) {
            Staff staff = new Staff(p[6], p[7], Integer.parseInt(p[8]), p[9]);
            attraction.assignOperator(staff);
        }
    }

    private static void parseVisitor(Park park, String[] p, boolean waiting) {
        // WAIT/HIST,attractionId,visitorId,name,age,ticket
        if (p.length < 6) {
            throw new IllegalArgumentException("not enough visitor fields");
        }
        Attraction attraction = park.findById(p[1]);
        if (attraction == null) {
            System.out.println("Visitor references unknown attraction " + p[1] + ", skipped.");
            return;
        }
        Visitor visitor = new Visitor(p[2], p[3], Integer.parseInt(p[4]), p[5]);
        if (waiting) {
            attraction.joinLine(visitor);
        } else {
            attraction.recordServed(visitor);
        }
    }

    private static void writeVisitor(BufferedWriter writer, String tag, String attractionId, Visitor v)
            throws IOException {
        writer.write(tag + "," + attractionId + "," + v.getId() + "," + v.getName()
                + "," + v.getAge() + "," + v.getTicketType());
        writer.newLine();
    }

    private static String staffField(Staff staff) {
        if (staff == null) {
            return "-,-,-,-";
        }
        return staff.getId() + "," + staff.getName() + "," + staff.getAge() + "," + staff.getRole();
    }

    private static String typeOf(Attraction attraction) {
        return attraction instanceof Ride ? "RIDE" : "SHOW";
    }
}
