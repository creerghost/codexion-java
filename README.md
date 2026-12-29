# codexion-java

Java 21 multithreading rewrite of `codexion` (42 concurrency simulation: coders, USB dongles with cooldown, FIFO/EDF scheduler, and burnout monitor).

## Requirements

- OpenJDK 21 (`javac`, `java`)
- `make`

## Build & Run

```sh
make
make run ARGS="5 800 200 200 200 7 50 edf"
make clean
```

## Layout

```text
src/
├── main/java/codexion/   # Production sources
└── test/java/codexion/   # Test sources
```



2. **`SimulationConfig.java`** (`record`)

   - Immutable config holding the 8 CLI parameters (matching your C `t_args`):
     - `int numCoders` (`> 0`)
     - `long timeToBurnout` (`>= 0`)
     - `long timeToCompile` (`>= 0`)
     - `long timeToDebug` (`>= 0`)
     - `long timeToRefactor` (`>= 0`)
     - `int numCompilesRequired` (`> 0`)
     - `long dongleCooldown` (`>= 0`)
     - `SchedulerMode schedulerMode` (non-null)
   - Validate those constraints in the record's **compact constructor** (throw `IllegalArgumentException` on invalid values).