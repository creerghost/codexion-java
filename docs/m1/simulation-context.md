# SimulationContext — Java Notes

## Class Structure (vs Python)
In Java, **fields** and **methods** live directly in the class body — never nested inside the constructor:
- Declare fields at the top of the class.
- Constructor (exact same name as the class) validates inputs and assigns `private final` fields.
- Methods (`config()`, `clock()`, `isRunning()`, `stop()`) are siblings of the constructor.

```java
public class SimulationContext {
    private final SimulationConfig config;
    private volatile boolean running = true;

    public SimulationContext(SimulationConfig config, SimulationClock clock) {
        if (config == null || clock == null) throw new IllegalArgumentException("...");
        this.config = config;
    }

    public SimulationConfig config() { return config; }
}
```

## Why Constructors & Getters Exist
- Java requires every unassigned `private final` field to be initialized in the constructor.
- Because fields are `private`, getters expose read-only access to other classes.

## `volatile` for Stop Flags (M445015)
- Guarantees every write to `running` is immediately visible to all threads (prevents stale CPU cache reads).
- Replaces C's `mutex_lock → read/write bool → mutex_unlock` pattern for simple flags/timestamps.
- **Note:** `volatile` gives visibility, **not** atomicity for compound ops like `count++` (use `AtomicInteger` or locks for that).
