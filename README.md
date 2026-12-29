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
