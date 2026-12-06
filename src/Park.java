import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Part 6: Manages the whole collection of attractions in the park.
 * Attractions are stored in a Map keyed by ID for single-step lookup,
 * and distinct visitors are collected in a Set so repeats count once.
 */
public class Park {
    private final Map<String, Attraction> attractionsById = new HashMap<>();

    /** Registers an attraction under its numeric ID. */
    public String register(Attraction attraction) {
        if (attraction == null) {
            return "Register failed: attraction cannot be null.";
        }
        if (attractionsById.containsKey(attraction.getId())) {
            return "Register failed: ID " + attraction.getId() + " is already in use.";
        }
        attractionsById.put(attraction.getId(), attraction);
        return "Registered " + attraction + " into the park.";
    }

    /** @return the attraction with this ID, or null if none matches. */
    public Attraction findById(String id) {
        if (id == null) {
            return null;
        }
        return attractionsById.get(id);
    }

    /**
     * @return how many "seats" this attraction has served. A visitor who
     *         returns on another cycle counts again here.
     */
    public int seatsServed(Attraction attraction) {
        return attraction == null ? 0 : attraction.historyCount();
    }

    /**
     * @return how many distinct visitors the park admitted across the day.
     *         The same visitor attending more than once counts only once,
     *         relying on Visitor's equals/hashCode by ID.
     */
    public int distinctVisitors() {
        Set<Visitor> unique = new HashSet<>();
        for (Attraction attraction : attractionsById.values()) {
            unique.addAll(attraction.getHistory());
        }
        return unique.size();
    }

    public Collection<Attraction> allAttractions() {
        return attractionsById.values();
    }

    /** Exposed for backup/restore. */
    public Map<String, Attraction> getAttractions() {
        return attractionsById;
    }
}
