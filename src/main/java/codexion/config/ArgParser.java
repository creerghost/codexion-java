package codexion.config;

// final on a class = cannot be subclassed (utility class idiom)
public final class ArgParser {
    // blocks "new ArgParser()" at compile time
    private ArgParser() {}

    public static SimulationConfig parse(String[] args) {
        if (args == null || args.length != 8) throw new IllegalArgumentException(
            "usage: make run ARGS=\"num_coders time_to_burnout time_to_compile " +
            "time_to_debug time_to_refactor number_of_compiles " +
            "dongle_cooldown scheduler_mode (fifo or edf, case insensitive)\""
        );

        int numCoders = parseInt(args[0], "number of coders");
        long timeToBurnout = parseLong(args[1], "time to burnout");
        long timeToCompile = parseLong(args[2], "time to compile");
        long timeToDebug = parseLong(args[3], "time to debug");
        long timeToRefactor = parseLong(args[4], "time to refactor");
        int numCompilesRequired = parseInt(args[5], "number of compiles required");
        long dongleCooldown = parseLong(args[6], "dongle cooldown");
        SchedulerMode schedulerMode = SchedulerMode.fromString(args[7]);

        return new SimulationConfig(
            numCoders,
            timeToBurnout,
            timeToCompile,
            timeToDebug,
            timeToRefactor,
            numCompilesRequired,
            dongleCooldown,
            schedulerMode
        );
    }

    // === Implementations of parseInt and parseLong with custom messages ===

    private static int parseInt(String raw, String name) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                name + " must be a valid integer, got: " + raw, e
            );
        }
    }

    private static long parseLong(String raw, String name) {
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                name + " must be a valid integer, got: " + raw, e
            );
        }
    }
}
