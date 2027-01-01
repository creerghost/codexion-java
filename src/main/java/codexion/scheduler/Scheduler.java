package codexion.scheduler;

import codexion.runtime.SimulationContext;
import codexion.workers.Coder;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class Scheduler implements Runnable {
    private final List<Dongle> dongles;
    private final SimulationContext context;
    private final CountDownLatch startGate;

    private boolean notified = false;
    private long nextSequence = 0;

    private List<Coder> coders = List.of();

    public Scheduler(
        List<Dongle> dongles,
        SimulationContext context,
        CountDownLatch startGate
    ) {
        this.dongles = dongles;
        this.context = context;
        this.startGate = startGate;
    }

    public synchronized boolean requestDongles(Coder coder) {
        if (!context.isRunning()) return false;
        DongleRequest request = new DongleRequest(
            coder.id(),
            coder.lastCompileStartMs() + context.config().timeToBurnout(),
            nextSequence++
            );

        coder.leftDongle().addRequest(request);
        if (coder.rightDongle() != coder.leftDongle())
            coder.rightDongle().addRequest(request);
        notified = true;
        notifyAll();
        return true;
    }

    public void setCoders(List<Coder> inputCoders) {
        if (inputCoders == null) throw new IllegalArgumentException(
            "coders should not be null"
            );
        coders = inputCoders;
    }

    // for each coder in coders
    private void wakeAllGates() {
        for (Coder coder : coders) {
            coder.gate().open();
        }
    }

    private boolean tryGrantAny(long nowMs) {
        for (Coder coder : coders) {
            if (tryGrantCoder(coder, nowMs) == true) return true;
        }
        return false;
    }

    private boolean tryGrantCoder(Coder coder, long nowMs) {
        Dongle left = coder.leftDongle();
        Dongle right = coder.rightDongle();
        Dongle first, second;

        if (left == right) return false;
    
        if (left.id() < right.id()) {
            first = left;
            second = right;
        }
        else {
            first = right;
            second = left;
        }

        synchronized (first) {
            synchronized (second) {
                if (!left.isAvailableFor(coder.id(), nowMs)
                    || !right.isAvailableFor(coder.id(), nowMs)) return false;
                left.grantToHead();
                right.grantToHead();
            }
        }
        coder.markCompileStart(nowMs);
        coder.gate().open();
        return true;
    }

    public synchronized void notifyScheduler() {
        notified = true;
        notifyAll();
    }

    private synchronized void waitLocked() throws InterruptedException {
        notified = false;
        long nowMs = context.clock().nowMs();
        long earliest = findNextCooldown(nowMs);
        if (earliest > nowMs)
            wait(earliest - nowMs);
        else while (!notified && context.isRunning()) wait();
    }

    private long findNextCooldown(long nowMs) {
        long earliest = -1;
        for (Dongle dongle : dongles) {
            long cooldownAt = dongle.waitingCooldownAt(nowMs);
            if (cooldownAt > 0 && (earliest <0 || cooldownAt < earliest))
                earliest = cooldownAt;
        }
        return earliest;
    }

    @Override
    public void run() {
        try {
            startGate.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return ;
        }
        try {
                synchronized (this) {
                    while (context.isRunning()) {
                        if (!tryGrantAny(context.clock().nowMs())) waitLocked();
                    }
                }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            } finally {
            wakeAllGates();
        }
    }
}
