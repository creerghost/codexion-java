package codexion.runtime;

import codexion.config.SimulationConfig;

public class SimulationContext {
    // java DECLARES field inside the class, and ASSIGNS them in constructor
    // every private final field should be in constructor
    private final SimulationConfig config;
    private final SimulationClock clock;
    // volatile: every write to this field is visible to all threads
    // volatile: for stop flags, status values ...
    // in C: mutex lock -> take value -> mutex unlock -> return value
    private volatile boolean running = true;

    public SimulationContext(SimulationConfig config, SimulationClock clock) {
        if (config == null || clock == null) throw new IllegalArgumentException(
            "config and clock must not be null"
        );

        this.clock = clock;
        this.config = config;
    }

    public SimulationConfig config() {
        return config;
    }

    public SimulationClock clock() {
        return clock;
    }

    public boolean isRunning() {
        return running;
    }

    public void stop() {
        running = false;
    }
}
