package codexion.scheduler;

import codexion.config.SchedulerMode;
import java.util.PriorityQueue;
import java.util.concurrent.Semaphore;

public class Dongle {
    private final int id;
    private final Semaphore mutex = new Semaphore(1);
    private final PriorityQueue<DongleRequest> queue;
    private boolean busy = false;
    private long availableAtMs = 0;

    public Dongle(int id, SchedulerMode mode) {
        this.id = id;
        this.queue = new PriorityQueue<>(DongleRequest.comparatorFor(mode));
    }

    public void addRequest(DongleRequest request) {
        mutex.acquireUninterruptibly();
        try {
            if (request == null) throw new IllegalArgumentException(
                "request must not be null"
            );
            queue.add(request);
        } finally {
            mutex.release();
        }
    }

    public void release(long releaseTimeMs, long cooldownMs) {
        mutex.acquireUninterruptibly();
        try {
            busy = false;
            availableAtMs = releaseTimeMs + cooldownMs;
        } finally {
            mutex.release();
        }
    }

    public int id() {
        return id;
    }

    void lock() {
        mutex.acquireUninterruptibly();
    }

    void unlock() {
        mutex.release();
    }

    boolean isAvailableFor(int coderId, long nowMs) {
        DongleRequest head = queue.peek();
        if ((!busy && availableAtMs <= nowMs)
                && (head != null)
                && (head.coderId() == coderId)) return true;
        return false;
    }

    void grantToHead() {
        queue.poll();
        busy = true;
    }

    long availableAtMs() {
        return availableAtMs;
    }

    long waitingCooldownAt(long nowMs) {
        mutex.acquireUninterruptibly();
        try {
            if (!busy && !queue.isEmpty() && availableAtMs > nowMs)
                return availableAtMs;
            else return -1;
        } finally {
            mutex.release();
        }
    }
}
