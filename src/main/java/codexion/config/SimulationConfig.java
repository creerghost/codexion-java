package codexion.config;

// record = frozen dataclass
public record SimulationConfig(
    int numCoders,
    long timeToBurnout,
    long timeToCompile,
    long timeToDebug,
    long timeToRefactor,
    int numCompilesRequired,
    long dongleCooldown,
    SchedulerMode schedulerMode
) {
    // constuctor
    public SimulationConfig {
        requirePositive(numCoders, "number of coders");
        requireNonNegative(timeToBurnout, "time to burnout");
        requireNonNegative(timeToCompile, "time to compile");
        requireNonNegative(timeToDebug, "time to debug");
        requireNonNegative(timeToRefactor, "time to refactor");
        requirePositive(numCompilesRequired, "number of compiles required");
        requireNonNegative(dongleCooldown, "dongle cooldown");
        // defensive check: caller could bypass fromString and pass null directly
        if (schedulerMode == null) throw new IllegalArgumentException(
            "scheduler must be \"fifo\" or \"edf\""
        );
    }

    // helpers (shorter code + keep errors uniform)
    private static void requirePositive(int value, String name) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be > 0, got: " + value);
        }
    }

    private static void requireNonNegative(long value, String name) {
        if (value < 0) {
            throw new IllegalArgumentException(name + " must be >= 0, got: " + value);
        }
    }
}
