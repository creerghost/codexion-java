# Scheduler — Java Notes

## Enhanced `for` Loop
Read `:` as "in" (equivalent to Python's `for coder in coders:`):

```java
for (Coder coder : coders) {
    coder.gate().open();
}
```

## Deadlock Prevention: Lock Ordering + Nested `try / finally`
Always lock two dongles in ascending `id` order (breaks Coffman's circular-wait condition, M445015 Q11). Pair each `lock()` with its own `try / finally` so `second.unlock()` only runs if `second.lock()` succeeded:

```java
first.lock();
try {
    second.lock();
    try {
        if (!left.isAvailableFor(coder.id(), nowMs)
                || !right.isAvailableFor(coder.id(), nowMs)) return false;
        left.grantToHead();
        right.grantToHead();
    } finally {
        second.unlock();
    }
} finally {
    first.unlock();
}
```

## Propagating Checked Exceptions (`throws`)
Adding `throws InterruptedException` on `waitLocked()` lets an interrupt jump straight into `run()`'s `catch` + `finally { wakeAllGates(); mutex.unlock(); }` in one place.

## Cooldown Wait (`awaitNanos`)
When a queued coder is waiting on a dongle's cooldown, `condition.awaitNanos((earliest - nowMs) * 1_000_000L)` sleeps until cooldown ends or an earlier signal arrives.
