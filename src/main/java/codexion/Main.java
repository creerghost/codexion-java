package codexion;

import codexion.config.ArgParser;
import codexion.config.SimulationConfig;
import codexion.runtime.SimulationApp;
import codexion.runtime.SimulationClock;
import codexion.runtime.SimulationContext;


public final class Main {
    public static void main(String[] args) {
        try {
            SimulationConfig config = ArgParser.parse(args);
            SimulationClock clock = new SimulationClock();
            SimulationContext context = new SimulationContext(config, clock);
            new SimulationApp(context).run();
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
