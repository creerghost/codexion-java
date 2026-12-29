package codexion.runtime;

public class SimulationClock {

    private volatile long startNanos = System.nanoTime();

    public void start() {
        startNanos = System.nanoTime();
    }

    // clock for deadlines/cooldowns
    // for readability we can write '_' between digits
    public long nowMs() {
        return System.nanoTime() / 1_000_000L;
    }

    public long elapsedMs() {
        return (System.nanoTime() - startNanos) / 1_000_000L;
    }

    public void interruptibleSleep(long durationMs, SimulationContext context) {
        if (durationMs <= 0) return;
        long endNanos = System.nanoTime() + durationMs * 1_000_000L;

        while (context.isRunning() && System.nanoTime() < endNanos) {
            // Thread.sleep() requires to catch the exception
            try {
                Thread.sleep(0, 500_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
