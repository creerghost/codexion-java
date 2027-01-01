package codexion.runtime;

public class SimulationLogger {
    private final SimulationContext context;

    public SimulationLogger(SimulationContext context) {
        if (context == null) throw new IllegalArgumentException(
            "context must not be null"
        );
        this.context = context;
    }

    // it locks 'this' -> logger
    public synchronized void logState(int coderId, String state) {
        if (context.isRunning()) {
            System.out.println(
                context.clock().elapsedMs() + " " + coderId + " " + state
            );
        }
    }

    public synchronized void logCompileStart(int coderId) {
        if (context.isRunning()) {
            long ts = context.clock().elapsedMs();
            System.out.println(ts + " " + coderId + " has taken a dongle");
            System.out.println(ts + " " + coderId + " has taken a dongle");
            System.out.println(ts + " " + coderId + " is compiling");
        }
    }

    public synchronized void logBurnout(int coderId) {
        if (context.isRunning()) {
            context.stop();
            System.out.println(
                context.clock().elapsedMs() + " " + coderId + " burned out"
            );
        }
    }
}
