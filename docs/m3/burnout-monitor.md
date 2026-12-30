# BurnoutMonitor — Java Notes

## Checking All Coders vs First Coder
Track `boolean allFinished = true;` across the whole scan before stopping — stopping inside the loop on the first coder reaching `numCompilesRequired` ends the simulation too early.

```java
while (context.isRunning()) {
    boolean allFinished = true;
    for (Coder coder : coders) {
        if (coder.compilesDone() < context.config().numCompilesRequired())
            allFinished = false;
        if (context.clock().nowMs()
                > coder.lastCompileStartMs() + context.config().timeToBurnout()) {
            logger.logBurnout(coder.id());
            scheduler.notifyScheduler();
            return;
        }
    }
    if (allFinished) {
        context.stop();
        scheduler.notifyScheduler();
        return;
    }
    // sleep once per full scan, outside the for-loop
}
```

## Cooperative Shutdown Chain
1. `BurnoutMonitor` sets `context.stop()` (or `logger.logBurnout`, which calls `context.stop()` under the log lock) and calls `scheduler.notifyScheduler()`.
2. `Scheduler.run()` wakes up, exits `while (context.isRunning())`, and opens all coder gates in `finally`.
3. Waiting `Coder` threads wake up, see `!context.isRunning()`, and exit cleanly.
