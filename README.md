# A2-username — Theme Park Attraction & Visitor Management System

PROG2004 Object Oriented Programming, Assessment 2.
A console-only backbone that models park people, attractions, waiting lines,
visit histories, park-wide management, backup/restore and concurrent operation.

## How to compile and run

Requirements: JDK 11 or later.

Command line (from the project root):

```
javac -encoding UTF-8 -d out src/*.java
java -cp out AssignmentTwo
```

Or open the `src` folder in your IDE and run `AssignmentTwo` (it contains `main`).

## Source layout

| Class | Role |
| --- | --- |
| `Person` | Abstract shared identity: numeric ID, name, age, validation |
| `Staff` | Park staff; can inspect any `Inspectable` item |
| `Visitor` | Visitor; `Comparable` by age, equality by ID, name+age comparator |
| `Inspectable` | Interface for anything staff can inspect (close/reopen/result) |
| `Attraction` | Abstract shared attraction machinery: line, history, operator, batch, cycles |
| `Ride` | Runs only with an operator, a waiting visitor and not closed; inspectable |
| `Show` | Runs with an operator even to an empty house; not inspectable |
| `Toilet` | Facility, not an attraction; implements `Inspectable` |
| `Park` | Holds attractions in a Map; reports seats and distinct visitors |
| `ParkBackup` | Text-file backup/restore with graceful missing/corrupted file handling |
| `AssignmentTwo` | Main entry point; eight commented demonstration sections |

## Collections used

| Collection | Where | Why |
| --- | --- | --- |
| `Queue` / `LinkedList` | Waiting line | FIFO arrival order, no fixed capacity |
| `List` / `ArrayList` | Visit history | Grows freely; repeats allowed (same visitor may return) |
| `Map` / `HashMap` | Park attractions by ID | Single-step lookup by identifier |
| `Set` / `HashSet` | Distinct park visitors | Uniqueness by Visitor equals/hashCode; repeats count once |
| `Comparator` | History ordering by name then age | Independent ordering separate from the age natural order |

## Parts demonstrated in `main`

1. People modelling (encapsulation, toString, equals/hashCode, age ordering)
2. Attraction family + Toilet, operator link, inspection through the interface
3. Waiting line: join, serve next, display in arrival order
4. Visit history: record, contains, count, display, order by age / by name+age
5. Run cycles: ride/show rules, refusals with reasons, cycle count
6. Park management: register, lookup by ID, seats, distinct visitors
7. Backup and restore: file save/load, missing and corrupted file handling
8. Concurrent operation: thread pool, AtomicInteger park-wide total, wait for all
