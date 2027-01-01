package codexion.scheduler;

import codexion.config.SchedulerMode;
import java.util.PriorityQueue;

public class Dongle {
    private final int id;
    private final PriorityQueue<DongleRequest> queue;
    private boolean busy = false;
    private long availableAtMs = 0;

    public Dongle(int id, SchedulerMode mode) {
        this.id = id;
        this.queue = new PriorityQueue<>(DongleRequest.comparatorFor(mode));
    }

    public synchronized void addRequest(DongleRequest request) {
        if (request == null) throw new IllegalArgumentException(
            "request must not be null"
        );
        queue.add(request);
    }

    public synchronized void release(long releaseTimeMs, long cooldownMs) {
        busy = false;
        availableAtMs = releaseTimeMs + cooldownMs;
    }

    public int id() {
        return id;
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

    synchronized long waitingCooldownAt(long nowMs) {
        if (!busy && !queue.isEmpty() && availableAtMs > nowMs)
            return availableAtMs;
        else return -1;
    }
}
