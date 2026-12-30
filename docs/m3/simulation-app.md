# SimulationApp — Java Notes

## `List<T>` & `ArrayList<>`
Program to the `List<T>` interface, instantiate `ArrayList<>(capacity)` (like Python `list` / C++ `std::vector`). Access elements with `.get(i)` and add with `.add(...)`.

```java
List<Dongle> dongles = new ArrayList<>(count);
for (int i = 0; i < count; i++) {
    dongles.add(new Dongle(i, context.config().schedulerMode()));
}
```

## Breaking Circular Dependencies
`Coder` needs `Scheduler` and `Scheduler` needs `List<Coder>`. Construct `Scheduler` first, build `List<Coder>` passing `scheduler`, then attach with `scheduler.setCoders(coders)` before starting any thread.

## Thread Lifecycle (`start()` vs `run()` & `join()`)
- Wrap each `Runnable` in `new Thread(runnable, "Name")`.
- **Always call `t.start()`** (spawns OS thread) — calling `t.run()` runs synchronously on `main` (M445015 checklist #4).
- Stamp `clock.start()` and initial `markCompileStart(nowMs)`, then release all threads together with `startGate.countDown()`.
- Call `t.join()` on every thread so `main` waits for clean shutdown.

```java
schedulerThread.start();
monitorThread.start();
for (Thread t : coderThreads) t.start();

context.clock().start();
long nowMs = context.clock().nowMs();
for (Coder c : coders) c.markCompileStart(nowMs);
startGate.countDown();
```
