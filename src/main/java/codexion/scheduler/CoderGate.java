package codexion.scheduler;

public class CoderGate {
    private boolean ready = false;

    public synchronized void awaitOpen() {
        try {
            while (!ready) wait();
            ready = false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public synchronized void open() {
        ready = true;
        notifyAll();
    }
}
