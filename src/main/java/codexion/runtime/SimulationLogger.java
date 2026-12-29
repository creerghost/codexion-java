package codexion.runtime;

import java.util.concurrent.locks.ReentrantLock;

public class SimulationLogger {
    private final SimulationContext context;
    private final ReentrantLock mutex = new ReentrantLock();

    public SimulationLogger(SimulationContext context) {
        if (context == null) throw new IllegalArgumentException(
            "context must not be null"
        );
        this.context = context;
    }

    public void logState(int coderId, String state) {
        mutex.lock();
        try {
            if (context.isRunning()) {
                System.out.println(
                    context.clock().elapsedMs() + " " + coderId + " " + state
                );
            }
        } finally {
            mutex.unlock();
        }
    }

    public void logCompileStart(int coderId) {
        mutex.lock();
        try {
            if (context.isRunning()) {
                long ts = context.clock().elapsedMs();
                System.out.println(ts + " " + coderId + " has taken a dongle");
                System.out.println(ts + " " + coderId + " has taken a dongle");
                System.out.println(ts + " " + coderId + " is compiling");
            }
        } finally {
            mutex.unlock();
        }
    }

    public void logBurnout(int coderId) {
        mutex.lock();
        try {
            if (context.isRunning()) {
                context.stop();
                System.out.println(
                    context.clock().elapsedMs() + " " + coderId + " burned out"
                );
            }
        } finally {
            mutex.unlock();
        }
    }
}
