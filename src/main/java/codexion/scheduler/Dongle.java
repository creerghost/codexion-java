package codexion.scheduler;

import codexion.config.SchedulerMode;
import java.util.PriorityQueue;
import java.util.concurrent.locks.ReentrantLock;

public class Dongle {
    private final int id;
    private final ReentrantLock mutex = new ReentrantLock();
    private final PriorityQueue<DongleRequest> queue;
    private boolean busy = false;
    private long availableAtMs = 0;

    public Dongle(int id, SchedulerMode mode) {
        this.id = id;
        this.queue = new PriorityQueue<>(DongleRequest.comparatorFor(mode));
    }

    public void addRequest(DongleRequest request) {
        mutex.lock();
        try {
            if (request == null) throw new IllegalArgumentException(
                "request must not be null"
            );
            queue.add(request);
        } finally {
            mutex.unlock();
        }
    }

    public void release(long releaseTimeMs, long cooldownMs) {
        mutex.lock();
        try {
            busy = false;
            availableAtMs = releaseTimeMs + cooldownMs;
        } finally {
            mutex.unlock();
        }
    }

    public int id() {
        return id;
    }

    void lock() {
        mutex.lock();
    }

    void unlock() {
        mutex.unlock();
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
        mutex.lock();
        try {
            if (!busy && !queue.isEmpty() && availableAtMs > nowMs)
                return availableAtMs;
            else return -1;
        } finally {
            mutex.unlock();
        }
    }
}
