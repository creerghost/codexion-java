# SimulationClock — Java Notes

## Field Initialization vs Constructor
When a class needs no caller arguments, initializing a field directly lets Java generate the default `new SimulationClock()` constructor automatically:

```java
private volatile long startNanos = System.nanoTime();
```

`volatile` ensures all worker threads immediately see the updated timestamp when `start()` is called right before releasing the start gate.

## Monotonic Time (`System.nanoTime()`)
- Use `System.nanoTime()` for elapsed time, deadlines, and cooldowns — never `System.currentTimeMillis()`, which can jump on OS clock sync (M445015 guide, p. 11).
- Underscores in numeric literals (`1_000_000L`) improve readability; `L` marks a `long`.
- Keep units consistent (compare nanos to nanos, ms to ms).

```java
long endNanos = System.nanoTime() + durationMs * 1_000_000L;
```

## `Thread.sleep()` & `InterruptedException` (M445015, p. 3)
- `Thread.sleep(ms, nanos)` puts the thread in `TIMED_WAITING` and throws checked `InterruptedException` (must be caught or declared `throws`).
- Catching `InterruptedException` clears the thread's interrupt flag — **always restore it** before exiting:

```java
try {
    Thread.sleep(0, 500_000); // 0.5 ms slice
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
    break;
}
```
