# CoderGate — Java Notes

## `ReentrantLock` + `Condition` (M445015)
Replaces C's `pthread_mutex_t` + `pthread_cond_t`. One lock can create multiple separate wait queues via `mutex.newCondition()`.

- `await()` atomically releases `mutex` and puts the thread in `WAITING` until signaled, then re-acquires `mutex` before returning.
- `signal()` wakes one waiting thread (`signalAll()` wakes all).

## Always `while`, Never `if`
Always check the wait condition in a `while` loop — guards against **spurious wakeups** and another thread changing the state before this thread re-acquires the lock (M445015 checklist #5):

```java
mutex.lock();
try {
    while (!ready) {
        readyCondition.await();
    }
    ready = false;
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
} finally {
    mutex.unlock();
}
```

## Signaling Side
Always mutate state (`ready = true`) and call `signal()` while holding the same `mutex`:

```java
mutex.lock();
try {
    ready = true;
    readyCondition.signal();
} finally {
    mutex.unlock();
}
```
