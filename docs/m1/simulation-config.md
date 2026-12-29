# SimulationConfig — Java Notes

## `record` (Frozen Dataclass)
`record` ≈ Python `@dataclass(frozen=True)`. Automatically generates:
- `private final` fields (immutable; safely visible across threads without locks)
- Canonical constructor + accessors **without `get`** (`cfg.numCoders()`)
- `equals()`, `hashCode()`, `toString()`

```java
public record SimulationConfig(
    int numCoders,
    long timeToBurnout,
    SchedulerMode schedulerMode
) { ... }
```

## `private final` Fields
- `private`: only accessible inside the class/record (compiler-enforced).
- `final`: assigned once in constructor, never reassigned (like C `const`).

## Compact Constructor & Type Invariants
Like Python's `__post_init__`, runs validation before fields are assigned (no parameter list, no `this.x = x`).

```java
public SimulationConfig {
    requirePositive(numCoders, "number of coders");
    if (schedulerMode == null) {
        throw new IllegalArgumentException("scheduler must be \"fifo\" or \"edf\"");
    }
}
```

Check `schedulerMode == null` here even if `fromString` checks it: any caller can bypass `fromString` and pass `null` directly to `new SimulationConfig(...)`.

## `private static` Helpers
Keeps repeated validation short and error messages uniform without exposing extra public methods:

```java
private static void requireNonNegative(long value, String name) {
    if (value < 0) {
        throw new IllegalArgumentException(name + " must be >= 0, got: " + value);
    }
}
```
