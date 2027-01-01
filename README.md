# codexion-java

Java 21 multithreading rewrite of my C implementation of the 42 `codexion` concurrency project ([`creerghost/codexion`](https://github.com/creerghost/codexion)) — coders share adjacent USB dongles with cooldowns, coordinated by a FIFO/EDF scheduler and a burnout monitor.

## Table of Contents

- [Overview](#overview)
- [Codebase Structure](#codebase-structure)
- [Architecture](#architecture)
- [C to Java Mapping](#c-to-java-mapping)
- [Runtime Lifecycle](#runtime-lifecycle)
- [Key Concurrency Guarantees](#key-concurrency-guarantees)
- [Instructions](#instructions)
- [Study Notes](#study-notes)

## Overview

`N` coders sit in a circle with `N` shared USB dongles (`coder i` uses dongles `i` and `(i + 1) % N`). Each coder repeatedly requests both adjacent dongles, compiles, releases them (starting a per-dongle cooldown), debugs, and refactors.

- **Scheduler (`FIFO` / `EDF`)** arbitrates dongle queues and grants both dongles atomically.
- **Burnout Monitor** stops the simulation as soon as any coder exceeds `time_to_burnout` without starting a compile, or once every coder reaches `number_of_compiles_required`.

## Codebase Structure

```text
.
├── Makefile
├── README.md
├── docs/
│   ├── m1/                       # Milestone 1 Java notes (enum, record, parser, clock, context)
│   ├── m2/                       # Milestone 2 Java notes (locks, conditions, generics, PriorityQueue)
│   └── m3/                       # Milestone 3 Java notes (Runnable, Thread, CountDownLatch, MESI)
└── src/main/java/codexion/
    ├── Main.java                 # CLI entry point and top-level error handling
    ├── config/
    │   ├── ArgParser.java        # Stateless CLI parser
    │   ├── SchedulerMode.java    # FIFO / EDF enum with case-insensitive parsing
    │   └── SimulationConfig.java # Immutable validated configuration record
    ├── runtime/
    │   ├── SimulationApp.java    # Wiring, synchronized startup, and thread join
    │   ├── SimulationClock.java  # Monotonic System.nanoTime() clock & interruptible sleep
    │   ├── SimulationContext.java# Shared config, clock, and volatile running flag
    │   └── SimulationLogger.java # ReentrantLock-serialized log output
    ├── scheduler/
    │   ├── CoderGate.java        # Per-coder ReentrantLock + Condition wakeup gate
    │   ├── Dongle.java           # Dongle lock, cooldown state, and PriorityQueue
    │   ├── DongleRequest.java    # Request record + FIFO/EDF Comparator
    │   └── Scheduler.java        # Request arbitration, atomic pair grants, cooldown waits
    └── workers/
        ├── BurnoutMonitor.java   # 0.5 ms burnout & completion monitor
        └── Coder.java            # Coder thread lifecycle (request -> compile -> debug -> refactor)
```

## Architecture

```mermaid
flowchart TD
    MAIN["Main"] --> APP["SimulationApp"]
    APP -->|creates| CTX["SimulationContext"]
    APP -->|creates| LOG["SimulationLogger"]
    APP -->|creates| DONGLES["Dongles (List)"]
    APP -->|creates| CODERS["Coders (List)"]
    APP -->|creates| SCHED["Scheduler"]
    APP -->|creates| MON["BurnoutMonitor"]

    CODERS -->|each owns| GATE["CoderGate"]
    CODERS -->|submit & notify| SCHED
    CODERS -->|release| DONGLES
    DONGLES -->|each owns| PQ["PriorityQueue (DongleRequest)"]
    SCHED -->|arbitrates| DONGLES
    SCHED -->|opens| GATE
    MON -->|reads volatile/atomic state| CODERS
    MON -->|stops| CTX
    MON -->|logs burnout| LOG
    MON -->|wakes shutdown| SCHED
```

## C to Java Mapping

| Original C (`codexion`) | Java 21 (`codexion-java`) |
| --- | --- |
| `t_args` struct + manual validation | `SimulationConfig` (`record` + compact constructor) |
| Custom binary min-heap (`t_queue`) | `PriorityQueue<DongleRequest>` + `Comparator` |
| `gettimeofday()` + `usleep()` | `System.nanoTime()` + `Thread.sleep(0, 500_000)` |
| `state_mutex` + `bool is_running` | `volatile boolean running` |
| `coder->data_mutex` | `volatile long lastCompileStartMs` + `AtomicInteger compilesDone` |
| `pthread_mutex_t` + `pthread_cond_t` | `ReentrantLock` + `Condition` (`await` / `awaitNanos` / `signalAll`) |
| Startup mutex barrier | `CountDownLatch(1)` start gate |
| Manual `malloc` / `free` rollback | Garbage Collector + `try / finally` unlocking |

## Runtime Lifecycle

```text
ArgParser.parse(args)
    -> create SimulationClock, SimulationContext, SimulationApp
    -> construct dongles, Scheduler, coders, BurnoutMonitor, CountDownLatch(1)
    -> start Scheduler, Monitor, and Coder threads (all park at startGate.await())
    -> stamp clock.start() and initialize each coder's lastCompileStartMs
    -> startGate.countDown() releases all threads at t = 0
    -> run until burnout or all coders reach numCompilesRequired
    -> stop context, notify Scheduler, open all CoderGates
    -> join all threads and exit
```

## Key Concurrency Guarantees

- **Deadlock prevention:** Coders request both dongles atomically; `Scheduler` locks dongle pairs in ascending `id` order using nested `try / finally`.
- **Cooldown handling:** Released dongles set `availableAtMs = releaseTimeMs + cooldownMs`; `Scheduler` uses `Condition.awaitNanos(...)` to wake at the earliest queued cooldown instead of busy-waiting.
- **No logs after burnout:** `SimulationLogger.logBurnout()` sets `context.stop()` while holding the log lock so queued state prints see `!isRunning()`.
- **One-coder edge case:** When `leftDongle == rightDongle`, only one request is enqueued, the scheduler never grants a pair, and the coder burns out cleanly without double-locking.
- **Clean shutdown:** On stop, `Scheduler` exits its loop and opens every `CoderGate` in `finally` so no coder thread hangs.

## Instructions

### Requirements

- OpenJDK 17+ (`javac`, `java`)
- `make`

### Build & Run

```sh
make
make run ARGS="5 800 200 200 200 7 50 edf"
```

Makefile targets:

```sh
make        # compile with --release 17 -Xlint:all
make run ARGS="..."
make clean  # remove out/
make re     # clean + build
```

### Arguments

All time values are in milliseconds. `scheduler` accepts `fifo` or `edf` (case-insensitive).

| Argument | Meaning | Constraint |
| --- | --- | --- |
| `number_of_coders` | Number of coder threads and dongles | `> 0` |
| `time_to_burnout` | Max time without starting a compile | `>= 0` (ms) |
| `time_to_compile` | Compile duration while holding two dongles | `>= 0` (ms) |
| `time_to_debug` | Debug duration after releasing dongles | `>= 0` (ms) |
| `time_to_refactor` | Refactor duration before next request | `>= 0` (ms) |
| `number_of_compiles_required` | Minimum compiles per coder to complete | `> 0` |
| `dongle_cooldown` | Cooldown after dongle release | `>= 0` (ms) |
| `scheduler` | Arbitration policy | `fifo` or `edf` |

### Examples

```sh
# 1 coder — must burn out around 200 ms
make run ARGS="1 200 100 100 100 3 10 edf"

# 4 coders FIFO — completes 3 compiles each with 0 burnouts
make run ARGS="4 800 100 100 100 3 20 fifo"

# 5 coders EDF — completes 4 compiles each with 0 burnouts
make run ARGS="5 800 100 100 100 4 20 edf"
```

## Study Notes

Short milestone notes capturing Java concepts and concurrency mechanics learned along the way are kept in [`docs/`](docs/):

- `docs/m1/` — enums, records, utility classes, `System.nanoTime()`, `volatile`
- `docs/m2/` — `ReentrantLock`, `Condition`, generics, `Comparator`, `PriorityQueue`
- `docs/m3/` — `Runnable`, `Thread`, `CountDownLatch`, `AtomicInteger`, MESI/barriers, lock ordering
