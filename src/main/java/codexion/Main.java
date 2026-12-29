package codexion;

public final class Main {
    public static void main(String[] args) {
        try {
            SimulationConfig config = ArgParser.parse(args);
            SimulationClock clock = new SimulationClock();
            SimulationContext context = new SimulationContext(config, clock);
            System.out.println(context.config());
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
