package codexion.workers;

import codexion.runtime.SimulationContext;
import codexion.runtime.SimulationLogger;
import codexion.scheduler.CoderGate;
import codexion.scheduler.Dongle;
import codexion.scheduler.Scheduler;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class Coder implements Runnable{
    private final int id;
    private final Dongle leftDongle;
    private final Dongle rightDongle;
    private final SimulationContext context;
    private final SimulationLogger logger;
    private final Scheduler scheduler;
    private final CountDownLatch startGate;

    private final CoderGate gate = new CoderGate();
    private volatile long lastCompileStartMs;
    private final AtomicInteger compilesDone = new AtomicInteger(0);

    public Coder(
        int id,
        Dongle leftDongle,
        Dongle rightDongle,
        SimulationContext context,
        SimulationLogger logger,
        Scheduler scheduler,
        CountDownLatch startGate
    ) {
        this.id = id;
        this.leftDongle = leftDongle;
        this.rightDongle = rightDongle;
        this.context = context;
        this.logger = logger;
        this.scheduler = scheduler;
        this.startGate = startGate;
    }

    public int id() {
        return id;
    }

    public Dongle leftDongle() {
        return leftDongle;
    }

    public Dongle rightDongle() {
        return rightDongle;
    }

    public CoderGate gate() {
        return gate;
    }

    public long lastCompileStartMs() {
        return lastCompileStartMs;
    }

    public void markCompileStart(long nowMs) {
        lastCompileStartMs = nowMs;
    }

    public int compilesDone() {
        return compilesDone.get();
    }

    @Override
    public void run() {
        try {
            startGate.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return ;
        }
        while (context.isRunning()) {
            if (!runCycle()) break;
        }
    }

    private boolean runCycle() {
        if (!scheduler.requestDongles(this)) return false;

        gate.awaitOpen();
        if (!context.isRunning()) return false;

        logger.logCompileStart(id);
        context.clock().interruptibleSleep(context.config().timeToCompile(), context);
        releaseDongles();
        if (!context.isRunning()) return false;

        compilesDone.incrementAndGet();

        logger.logState(id, "is debugging");
        context.clock().interruptibleSleep(context.config().timeToDebug(), context);
        if (!context.isRunning()) return false;

        logger.logState(id, "is refactoring");
        context.clock().interruptibleSleep(context.config().timeToRefactor(), context);

        return context.isRunning();
    }

    private void releaseDongles() {
        long nowMs = context.clock().nowMs();

        leftDongle.release(nowMs, context.config().dongleCooldown());
        if (rightDongle != leftDongle)
            rightDongle.release(nowMs, context.config().dongleCooldown());
        scheduler.notifyScheduler();
    }
}
