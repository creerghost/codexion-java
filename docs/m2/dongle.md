# Dongle — Java Notes

## `PriorityQueue` Is NOT Thread-Safe (M445015)
`java.util.PriorityQueue` is an unsynchronized min-heap (replaces C's manual heap). Because multiple coder threads push requests while the scheduler reads/polls them, **every access** to `queue`, `busy`, and `availableAtMs` must be protected by `mutex`:

```java
public void addRequest(DongleRequest request) {
    mutex.lock();
    try {
        if (request == null) throw new IllegalArgumentException("request must not be null");
        queue.add(request);
    } finally {
        mutex.unlock();
    }
}
```

## Diamond Operator `<>`
In `new PriorityQueue<>(DongleRequest.comparatorFor(mode))`, Java infers `<DongleRequest>` from the field type so you don't repeat it.

## Package-Private Lock Helpers & Deadlock Prevention
- Methods with no `public`/`private` modifier (`lock()`, `unlock()`, `isAvailableFor(...)`, `grantToHead()`) are **package-private** — visible only inside `codexion.scheduler`.
- Exposing `lock()`/`unlock()` lets `Scheduler` lock two dongles in ascending `id` order (breaks Coffman's circular-wait condition → prevents deadlock, M445015 Q11).

```java
DongleRequest head = queue.peek();
return !busy && availableAtMs <= nowMs && head != null && head.coderId() == coderId;
```
