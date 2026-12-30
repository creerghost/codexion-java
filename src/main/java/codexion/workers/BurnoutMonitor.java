package codexion.workers;

import codexion.runtime.SimulationContext;
import codexion.runtime.SimulationLogger;
import codexion.scheduler.Scheduler;
import java.util.List;
import java.util.concurrent.CountDownLatch;


public class BurnoutMonitor implements Runnable {
    private final List<Coder> coders;
    private final SimulationContext context;
    private final SimulationLogger logger;
    private final Scheduler scheduler;
    private final CountDownLatch startGate;

    public BurnoutMonitor(
        List<Coder> coders,
        SimulationContext context,
        SimulationLogger logger,
        Scheduler scheduler,
        CountDownLatch startGate
    ) {
        this.coders = coders;
        this.context = context;
        this.logger = logger;
        this.scheduler = scheduler;
        this.startGate = startGate;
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
            boolean allFinished = true;
            for (Coder coder : coders) {
                if (coder.compilesDone() < context.config().numCompilesRequired())
                    allFinished = false;
                if (context.clock().nowMs()
                    > coder.lastCompileStartMs() + context.config().timeToBurnout()) {
                        logger.logBurnout(coder.id());
                        scheduler.notifyScheduler();
                        return ;
                    }
            }
            if (allFinished) {
                context.stop();
                scheduler.notifyScheduler();
                return ;
            }
                try {
                    Thread.sleep(0, 500_000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return ;
                }
            }
        }

}