/**
 * Part 1: Common parent class for every person in the park.
 * Holds the shared identity details and validates them so an object
 * can never be put into an invalid state.
 */
public abstract class Person {
    private final String id;    // numbers only
    private final String name;
    private final int age;

    /**
     * Constructs a person with identity details.
     *
     * @param id   numeric-only identifier
     * @param name person's name
     * @param age  person's age in years
     */
    protected Person(String id, String name, int age) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("ID must contain numbers only: " + id);
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank.");
        }
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Age is out of a valid range: " + age);
        }
        this.id = id;
        this.name = name;
        this.age = age;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    @Override
    public String toString() {
        return "ID:" + id + ", Name:" + name + ", Age:" + age;
    }
}
