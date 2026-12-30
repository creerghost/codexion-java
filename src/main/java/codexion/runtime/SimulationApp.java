package codexion.runtime;

import codexion.scheduler.Dongle;
import codexion.scheduler.Scheduler;
import codexion.workers.BurnoutMonitor;
import codexion.workers.Coder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class SimulationApp {
    private final SimulationContext context;
    public SimulationApp(SimulationContext context) {this.context = context;}

    public void run() {
        CountDownLatch startGate = new CountDownLatch(1);
        SimulationLogger logger = new SimulationLogger(context);
        int count = context.config().numCoders();
        List<Dongle> dongles = new ArrayList<>(count);
        List<Coder> coders = new ArrayList<>(count);
        for (int i = 0; i < count; i++)
            dongles.add(new Dongle(i, context.config().schedulerMode()));

        Scheduler scheduler = new Scheduler(dongles, context, startGate);
        for (int i = 0; i < count; i++) {
            Dongle leftDongle = dongles.get(i);
            Dongle rightDongle = dongles.get((i + 1) % count);
            coders.add(new Coder(i + 1, leftDongle, rightDongle, context, 
                                 logger, scheduler, startGate));
        }
        scheduler.setCoders(coders);
        
        BurnoutMonitor monitor = new BurnoutMonitor(
            coders, context, logger, scheduler, startGate);

        Thread schedulerThread = new Thread(scheduler, "Scheduler");
        Thread monitorThread = new Thread(monitor, "BurnoutMonitor");
        List<Thread> coderThreads = new ArrayList<>(count);
        for (Coder coder : coders)
            coderThreads.add(new Thread(coder, "Coder-" + coder.id()));

        schedulerThread.start();
        monitorThread.start();
        for (Thread coderThread : coderThreads) coderThread.start();

        context.clock().start();
        long nowMs = context.clock().nowMs();
        for (Coder coder : coders) coder.markCompileStart(nowMs);
        startGate.countDown();

        try {
            schedulerThread.join();
            monitorThread.join();
            for (Thread coderThread : coderThreads) coderThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
