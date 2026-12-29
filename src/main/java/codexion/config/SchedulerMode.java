package codexion.config;

// without public it's pkg-priv and inaccessible from other pkgs
public enum SchedulerMode {
    FIFO,
    EDF;

    // basically staticmethod from python
    // helps to create enum from string
    public static SchedulerMode fromString(String value) {
        if (value == null) {
            // throw = raise keyword from python
            // new = allocates an object on a heap and runs in constr.
            // java GC cleans it up automatically
            throw new IllegalArgumentException(
                "scheduler must be \"fifo\" or \"edf\""
            );
        }
        // case switch pattern instead of if/else
        // case insensitive via methods below
        return switch (value.trim().toLowerCase()) {
            case "fifo" -> FIFO;
            case "edf" -> EDF;
            default -> throw new IllegalArgumentException(
                "unknown scheduler mode: " + value
            );
        };
    }
}
