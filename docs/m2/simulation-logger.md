# SimulationLogger — Java Notes

## `ReentrantLock` + `try / finally` (M445015)
`ReentrantLock` is Java's explicit mutex. **Always** put `unlock()` inside `finally` — if an exception is thrown inside the critical section without `finally`, the lock stays locked forever (deadlock).

```java
mutex.lock();
try {
    if (context.isRunning()) {
        System.out.println(context.clock().elapsedMs() + " " + coderId + " " + state);
    }
} finally {
    mutex.unlock();
}
```

## Atomic Multi-Line Timestamps
When one event prints multiple lines (`logCompileStart`), capture `elapsedMs()` **once** into a local variable `ts` so a millisecond tick can't split the lines across two timestamps:

```java
long ts = context.clock().elapsedMs();
System.out.println(ts + " " + coderId + " has taken a dongle");
System.out.println(ts + " " + coderId + " has taken a dongle");
System.out.println(ts + " " + coderId + " is compiling");
```

## Preventing Logs After Burnout
Calling `context.stop()` **inside** `mutex.lock()` in `logBurnout` ensures any thread waiting on `mutex` sees `isRunning() == false` once it enters — so no state line can ever print after `"burned out"`.
