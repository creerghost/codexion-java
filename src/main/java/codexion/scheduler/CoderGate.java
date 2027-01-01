package codexion.scheduler;

import java.util.concurrent.Semaphore;

public class CoderGate {
    private final Semaphore permit = new Semaphore(0);

    public void awaitOpen() {
        try {
            permit.acquire();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void open() {
        permit.release();
    }
}
