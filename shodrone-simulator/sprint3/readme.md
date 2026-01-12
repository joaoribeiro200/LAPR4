
---

# SCOMP Report

# Drone Simulation System – Hybrid Architecture

This system simulates a drone figure using a hybrid approach: a multi-threaded parent process coordinates several drone processes using **shared memory** and **POSIX semaphores**. The parent uses **dedicated threads** for **collision detection** and **report generation**, and synchronizes simulation steps in lockstep. Inter-thread communication is managed using **mutexes and condition variables**, and signal handling ensures responsive and safe execution.

---

## Component Diagram
```plantuml
    title Drone Simulation Component Diagram

    package "Main Processes & Threads" {
        component "Simulation Controller\n(controller.c)" as Controller
        component "Drone Process\n(drone.c)" as Drone
        component "Step Manager\n(step_manager.c)" as StepManager
        component "Collision Detector\n(collision_detector.c)" as CollisionDetector
        component "Report Generator\n(report_generator.c)" as ReportGenerator
    }

    package "Shared Infrastructure (IPC & Utilities)" {
        database "Shared Memory\n(sim_shared.c)" as SHM
        component "Synchronization\n(sim_sync.c, pthread)" as Sync
        component "OS Signals\n(signal.h, sim_signals.c)" as Signals
        component "Logging Utility\n(sim_log.c)" as Log
    }

    ' Creation and Control Relationships
    Controller --|> Drone : "forks (creates)"
    Controller --|> StepManager : "pthread_create (creates)"
    Controller --|> CollisionDetector : "pthread_create (creates)"
    Controller --|> ReportGenerator : "pthread_create (creates)"

    ' Interactions with Infrastructure
    Controller --> SHM : "Initializes"
    Controller --> Sync : "Initializes"

    Drone --> SHM : "Writes Position\nReads State"
    Drone --> Sync : "Syncs with\nStep Manager (semaphores)"
    Drone --> Signals : "Receives SIGUSR1 (collision)"

    StepManager --> Sync : "Controls Drones\n(sem_post/sem_wait)"
    StepManager --> SHM : "Updates current_step"
    StepManager ..> CollisionDetector : "Notifies (cond_signal)"

    CollisionDetector --> SHM : "Reads Positions\nUpdates 'has_collided'"
    CollisionDetector --> Signals : "Sends SIGUSR1 (kill)"
    CollisionDetector ..> ReportGenerator : "Notifies (cond_signal)"

    ReportGenerator --> SHM : "Reads full state\nto generate report"
    
    ' Logging Dependency (used by all)
    Controller --> Log
    Drone --> Log
    StepManager --> Log
    CollisionDetector --> Log
    ReportGenerator --> Log
```
---

## Updated User Story Implementation Overview

### US361 – Initialize Hybrid Simulation with Shared Memory

**User Goal:** Start simulation using a multithreaded parent process and child drone processes with shared memory.

**Implementation:**

* `main.c` allocates shared memory (via `shm_open`, `mmap`) to store drone positions and statuses.
* Each drone process is forked and receives:

    * Its unique drone ID
    * The name of its movement script
    * A reference to the shared memory segment and semaphores
* The parent process spawns threads (using `pthread_create`) for:

    * Collision detection
    * Report generation
* POSIX named semaphores are initialized for:

    * Global time step synchronization
    * Mutual exclusion for shared memory writes

---

### US362 – Implement Function-Specific Threads in the Parent Process

**User Goal:** Have independent threads for collision detection and report generation.

**Implementation:**

* `thread_manager.c` creates two threads:

    * **`collision_detection_thread`**: Loops through timestamps, scans drone positions, identifies collisions
    * **`report_generation_thread`**: Waits on a condition variable; appends to the log on notification
* Internal thread coordination uses:

    * `pthread_mutex_t` for shared data
    * `pthread_cond_t` to signal collision events
* Threads share access to:

    * `shared_memory_struct` (contains drone data, collision buffer)
    * `simulation_state` struct (flags, step index, control semaphores)

---

### US363 – Notify Report Thread via Condition Variables

**User Goal:** Inform the report thread in real time when a collision occurs.

**Implementation:**

* On detecting a collision:

    * The **collision detection thread** locks the collision buffer mutex
    * Updates the collision log in shared memory
    * Calls `pthread_cond_signal()` to wake the **report thread**
* The **report thread** waits on the same condition variable using `pthread_cond_wait()`
* Both threads synchronize access to shared structures with `pthread_mutex_lock`

---

### US364 – Enforce Step-by-Step Simulation Synchronization

**User Goal:** Ensure simulation progresses in lockstep using semaphores.

**Implementation:**

* A global **`step_ready` semaphore** signals when the parent is ready to proceed to the next timestamp
* Each drone waits on a **`drone_step` semaphore**, updated every simulation tick
* At each step:

    * The parent signals all `drone_step` semaphores
    * Drones update their position in shared memory
    * Parent waits until all drones complete (using a counter and a `barrier_sem`)
* Prevents race conditions and guarantees deterministic, timestamp-ordered execution

---

### US365 – Generate and Store Final Simulation Report

**User Goal:** Produce a structured report summarizing drone execution and safety.

**Implementation:**

* The **report generation thread** collects:

    * Execution statuses from shared memory (e.g., normal finish, terminated by signal)
    * Timestamped collision events (coordinates and drone IDs)
* The final report is stored in `simulation_report.txt`:

    * Total drones
    * Collision count and detail
    * Final verdict: **PASSED** or **FAILED**
* The report is updated dynamically when collisions occur and finalized after all drones finish

---

## Output Report Format

**simulation\_report.txt**

```txt
========== Final Simulation Report ==========
Simulation Completed at Step: 2 of 4
Total Drones: 2
Active Drones at End: 0

--- Drone Execution Statuses ---
Drone 0: COLLIDED (PID: 439, Final Pos: 20.00,20.00,5.00)
Drone 1: COLLIDED (PID: 440, Final Pos: 20.00,20.00,5.00)

--- Collision Events ---
Total Collision Pairs Detected: 1

--- Final Validation Result ---
Result: FAIL
Simulation failed due to 1 collision event(s).
================================================

```

---

## Console Output Example:

```txt
[INFO] [SHM] Initializing shared memory for 2 drones, 4 steps
[INFO] [STEP_MANAGER] --- Starting Step 1 / 3 (Active Drones: 2) ---
[WARN] [COLLISION_DETECTOR] COLLISION DETECTED: Drone 0 and Drone 1 at step 1
[INFO] [REPORT] ===== Simulation Report (Step: 1/4) =====
...
[INFO] [REPORT] Final report saved to simulation_report.txt
```

---

## Team Contribution

| Name                | Contribution (%) | Notes                                                         |
| ------------------- | ---------------- | ------------------------------------------------------------- |
| Rodrigo Faria       | 25%              | US363 (Condition variables), US365 (Reporting thread)         |
| João Miguel Ribeiro | 25%              | US361 (Shared memory setup), parent thread spawning           |
| João Pedro Ribeiro  | 25%              | US364 (Semaphore-based synchronization)                       |
| Rui Félix           | 25%              | US362 (Thread logic), drone-to-memory communication structure |

---

## Technologies

* Language: **C**
* Features: **Processes, Threads, Shared Memory, Semaphores, Signals**
* Tools: `fork()`, `pthread_create()`, `shm_open()`, `sem_open()`, `kill()`, `pthread_cond_t`

---

## Compilation & Execution

```bash
make
./build/simulator figures/basic_figure.fig
```

---

## Figure Validation Criteria

A simulation passes only if:

- All drones finish their scripts without exiting due to a collision.

- The total number of detected collision pairs is 0.

---