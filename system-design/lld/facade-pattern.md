### Facade Pattern

- A Facade is one class that gives callers a small, task-shaped API over a subsystem of many collaborating classes. The subsystem keeps its structure; the Facade just means nobody outside has to learn it.

### The Problem: the caller becomes the integrator
- Here is an elevator bank without a Facade. The caller has to know every collaborator, the order they run in, and what to do when one of them says no:

```java
// Caller code -- the pressButton handler in some UI class
RequestValidator validator = new RequestValidator(floorCount);
if (!validator.isServiceable(from, to)) return;

Request request = new Request(from, to, Direction.of(from, to));
DispatchStrategy strategy = new NearestCarStrategy();
Elevator chosen = strategy.select(elevators, request);
if (chosen == null) {
    pendingQueue.add(request);          // easy to forget
    return;
}
chosen.getStopList().insert(from);      // reaching two levels in
chosen.getStopList().insert(to);
chosen.setState(ElevatorState.MOVING);  // and mutating state directly
auditLog.record(request, chosen.getId());
```
- Three things are wrong, and all three are things interviewers mark down:
  - The knowledge leaked. Every caller now knows that dispatch can return nothing and that a pending queue exists. Add a second caller and the rule gets copy-pasted — and the copy will forget the queue.
  - chosen.getStopList().insert(...) reaches through one object to mutate another. That is a Law of Demeter violation, and it means Elevator cannot change how it stores stops without breaking the UI.
  - There is no single place to add a rule. “Don’t dispatch to an elevator in maintenance” has to be added to every call site.

### Real-World Example: Elevator Bank

![facade pattern - Elevator Bank](./img-lld/facade-pattern-uml.png)
- ElevatorSystem is the Facade. Note what the arrows do not show: nothing points back from a subsystem class to the Facade, and no caller arrow reaches past it. The subsystem classes stay public and independently testable — a Facade is an extra door, not a wall.

```java
// The Facade: one class, three verbs, no subsystem types in the signatures
public class ElevatorSystem {

    private final List<Elevator> elevators;
    private final DispatchStrategy strategy;
    private final RequestValidator validator;
    private final AuditLog auditLog;
    private final Deque<Request> pending = new ArrayDeque<>();

    public ElevatorSystem(int elevatorCount, int floorCount, DispatchStrategy strategy) {
        this.elevators = IntStream.rangeClosed(1, elevatorCount)
                                  .mapToObj(Elevator::new)
                                  .collect(Collectors.toList());
        this.strategy = strategy;
        this.validator = new RequestValidator(floorCount);
        this.auditLog = new AuditLog();
    }

    /**
     * The whole point of the class. A caller passes two floor numbers and gets
     * back a ticket; everything in between is this method's problem.
     */
    public RideTicket requestRide(int from, int to) {
        if (!validator.isServiceable(from, to)) {
            throw new UnserviceableFloorException(from, to);
        }
        Request request = new Request(from, to);

        Optional<Elevator> chosen = strategy.select(available(), request);
        if (chosen.isEmpty()) {
            pending.addLast(request);              // the rule lives here, once
            return RideTicket.queued(request.getId());
        }

        Elevator elevator = chosen.get();
        elevator.addStop(from);                    // Elevator owns its stop list
        elevator.addStop(to);
        auditLog.record(request, elevator.getId());
        return RideTicket.assigned(request.getId(), elevator.getId());
    }

    /** One tick of the simulation. Drains the pending queue as cars free up. */
    public void step() {
        elevators.forEach(Elevator::move);
        while (!pending.isEmpty()) {
            Request next = pending.peekFirst();
            Optional<Elevator> chosen = strategy.select(available(), next);
            if (chosen.isEmpty()) break;           // still nothing free, stop draining
            pending.removeFirst();
            chosen.get().addStop(next.getFrom());
            chosen.get().addStop(next.getTo());
        }
    }

    public SystemStatus status() {
        return new SystemStatus(
            elevators.stream().map(Elevator::snapshot).collect(Collectors.toList()),
            pending.size());
    }

    private List<Elevator> available() {
        return elevators.stream()
                        .filter(e -> e.getState() != ElevatorState.MAINTENANCE)
                        .collect(Collectors.toList());
    }
}

// Caller code now -- this is the part that gets graded
ElevatorSystem system = new ElevatorSystem(4, 20, new NearestCarStrategy());
RideTicket ticket = system.requestRide(3, 17);
system.step();
```

### The one rule that keeps a Facade honest

- No subsystem type may appear in a Facade’s signatures. requestRide(int, int) returns a RideTicket, not an Elevator. The moment a method hands back a live subsystem object, callers start reaching through it and you are back to chosen.getStopList().insert(...).
- This is also the test for whether you have written a Facade or just a shortcut class. Scan the public methods: if the parameter and return types are all requests, tickets, snapshots and primitives, it is a Facade. If Elevator, DispatchStrategy and Request are in there, it is a thin wrapper that has not actually hidden anything.
- 

