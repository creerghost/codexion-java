# Coder — Java Notes

## `implements Runnable` & `this.`
- Prefer `implements Runnable` over `extends Thread` (M445015, p. 1). Implement `@Override public void run()`.
- Unlike Python's `self.`, Java only needs `this.` when a parameter shadows a field (`this.id = id;`). In getters/setters with distinct names (`lastCompileStartMs = nowMs;`), omit `this.`.

## `volatile` vs `AtomicInteger` (M445015)
- **`volatile`** guarantees **visibility** (no stale CPU cache, no JIT register hoisting) and atomic single reads/writes (even 64-bit `long`).
  - Under the hood: compiler fences + memory barrier on write + CPU **MESI** cache coherence (invalidates other cores' copies; reads stay ~1 ns L1 hits).
  - Does **not** make `x++` atomic (`read → +1 → write` can lose updates).
- **`AtomicInteger`** uses hardware **CAS (Compare-And-Swap)** for lock-free atomic updates (`incrementAndGet()`).

```java
private volatile long lastCompileStartMs;              // direct overwrite
private final AtomicInteger compilesDone = new AtomicInteger(0); // atomic ++
```

## Synchronized Start (`CountDownLatch`)
All threads park on `startGate.await()` so `t = 0` starts simultaneously once `SimulationApp` calls `startGate.countDown()`.

```java
try {
    startGate.await();
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
    return;
}
```
