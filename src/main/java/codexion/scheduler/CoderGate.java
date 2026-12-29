package codexion.scheduler;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class CoderGate {
    private final ReentrantLock mutex = new ReentrantLock();
    private final Condition readyCondition = mutex.newCondition();
    private boolean ready = false;

    public void awaitOpen() {
        mutex.lock();
        try {
            while (!ready) {
                readyCondition.await();
            }
            ready = false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            mutex.unlock();
        }
    }

    public void open() {
        mutex.lock();
        try {
            ready = true;
            readyCondition.signal();
        } finally {
            mutex.unlock();
        }
    }
}
