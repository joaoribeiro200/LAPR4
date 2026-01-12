
---
# SCOMP Report

# Drone Simulation System

This system simulates a figure composed of multiple drones executing individual movement scripts. It validates the safety of the figure by checking for collisions in a time-synchronized environment using processes, pipes, and signals in C.

---

## Component Diagram

    +----------------------------+
    |        Main Program       |
    |        (main.c)           |
    +------------+-------------+
                 |
                 v
    +----------------------------+
    |    Figure Parser (C)      |
    |  figure_parser.c/.h       |
    | Parses .fig files         |
    +------------+-------------+
                 |
                 v
    +----------------------------+
    |  Drone Parser (C)         |
    |  drone_parser.c/.h        |
    | Reads .dms script files   |
    +------------+-------------+
                 |
                 v
    +----------------------------+
    |   Drone Controller        |
    |   drone.c/.h              |
    | Forks processes, handles  |
    | signals, runs movement    |
    +------------+-------------+
                 |
                 v   
    +----------------------------+
    |  Drone Matrix Builder     |
    |  drone_matrix.c/.h        |
    | Builds and updates 3D     |
    | matrix with positions     |
    +------------+-------------+
                 |
                 v
    +----------------------------+
    |     Simulation Engine     |
    |     simulation.c/.h       |
    | Controls time steps, sync,|
    | collision detection       |
    +------------+-------------+
                 |
                 v 
    +----------------------------+
    |         Reporter          |
    |     reporter.c/.h         |
    | Writes simulation_report  |
    +----------------------------+




---

## Example Drone Script Format

```txt
# drone_alpha.dms
0.0;0;0;5
0.5;20;0;5
1.0;25;20;5
1.5;0;20;5
2.0;0;0;5
2.5;0;0;0
```

```txt
# drone_beta.dms
0.0;10;0;5
0.5;10;20;5
1.0;20;20;5
1.5;0;0;5
2.0;10;0;5
2.5;10;0;0
```

Each line follows the format:

```
timestamp;x;y;z
```

---

## User Story Implementation Overview

User Story Implementation Overview
### US261 - Initiate Simulation for a Figure

#### User Goal: Start the simulation to verify drone paths before approval.

Implementation Approach:

*   The main process (main.c) initiates the simulation. First, it invokes `figure_parser.c` (`parse_figure_file`) to read the figure file (.fig) and obtain the names of the movement scripts (.dms) for each drone.
*   For each drone, `main.c` creates an anonymous pipe using `pipe()` for communication from the drone to the main process.
*   Next, `fork()` is used to create a child process (drone). The child process receives the write descriptor of its pipe and the name of its script. The parent process stores the child's PID and the read descriptor of the pipe.
*   Each drone process executes `drone_main` (drone.c), where it invokes `parse_drone_script` (drone_parser.c) to load its movements.
*   The main process (main.c) maintains a global array `all_drone_updates_log` to store all position messages received from the drones.

---

### US262 - Capture and Process Drone Movements

#### User Goal: Monitor each drone's movement over time.

Implementation Approach:

*   Each drone process (`drone_main` in drone.c), after parsing its script, iterates over the movements. For each movement, it constructs a `DroneDataMessage` (containing drone ID, timestamp, position, and an `is_final_update` flag).
*   This message is sent to the main process through the dedicated pipe using `write()`.
*   The main process (main.c), in a loop, reads `DroneDataMessage`s from all active drone pipes. The received messages are stored sequentially in the `all_drone_updates_log` array.
*   When a drone sends its final update (or its pipe is closed), the main process stops reading from that pipe.
*   After all data is collected, the `all_drone_updates_log` array is sorted by timestamp (and drone ID as a tie-breaker) using `qsort`. This sorted array serves as the primary data structure for movement analysis and collision detection.
*   The `DroneMatrix` (drone_matrix.c) is later built from this sorted log (`drone_matrix_build`), providing a structured representation of the data, although the primary collision detection in `simulation.c` operates directly on the sorted log.

---

### US263 - Detect Drone Collisions in Real Time

#### User Goal: Continuously detect and report drone collisions.

Implementation Approach:

*   Collision detection occurs in the `run_simulation_step_by_step` function (simulation.c), which is called by `main.c` after all drone updates are collected and sorted in `all_drone_updates_log`.
*   The function iterates over the unique timestamps present in the sorted log. For each timestamp:
    *   The positions of all active drones at that timestamp are collected.
    *   The distance between each pair of drones is calculated. If the squared distance is less than `COLLISION_DISTANCE_THRESHOLD` squared, a collision is recorded.
*   When a collision is detected:
    *   An entry is added to `collision_log` (managed by `main.c` and passed to `simulation.c`).
    *   `simulation.c` sends the `SIGUSR1` signal to the PIDs of the involved drones using `kill()`.
*   In the drone processes (`drone.c`):
    *   A signal handler (`handle_sigusr1`) is configured using `sigaction` for `SIGUSR1`. This handler writes an alert message to `stdout` and sets a `sigusr1_received_flag`. The `sa_mask` is filled with `sigfillset()` to block other signals during handler execution.
*   If the total number of collisions (`simulation_total_collisions`) exceeds `MAX_ALLOWED_COLLISIONS` (defined as 0 in `common.h` for termination on the first collision), `run_simulation_step_by_step` sends `SIGTERM` to all drone processes and returns a flag indicating early termination.
*   Drones also have a handler (`handle_sigterm`) for `SIGTERM`, which sets a `terminate_flag` to allow for graceful termination.

---

### US264 - Synchronize Drone Execution with Time Steps

#### User Goal: Ensure accurate simulation through step-by-step synchronization.

Implementation Approach:

*   Drone processes (`drone.c`) send all their position updates (with timestamps) to the main process (`main.c`) at once after reading their scripts. They do not wait for a synchronization signal from `main` to send each step.
*   The main process (`main.c`) collects all these `DroneDataMessage`s from all drones into the `all_drone_updates_log` array.
*   Effective synchronization occurs before the collision detection phase: `main.c` sorts the `all_drone_updates_log` by timestamp using `qsort`.
*   The `run_simulation_step_by_step` function (`simulation.c`) processes this sorted log. It advances timestamp by timestamp. For each distinct timestamp in the log, it considers all drone positions reported for that exact moment.
*   This way, all updates for a given "time step" (defined by the timestamps in the scripts) are processed together before advancing to the next time step, ensuring correct detection of synchronous collisions.

---

### US265 - Generate a Simulation Report

#### User Goal: Receive a report summarizing the safety and outcome of the simulation.

Implementation Approach:

*   After the simulation concludes (or is terminated early) and after `main.c` waits for (`waitpid()`) the termination of all drone processes, it collects their exit statuses.
*   `main.c` calls the `generate_simulation_report` function (`reporter.c`).
*   This function receives: the total number of drones, an array with textual descriptions of each drone's final state (e.g., "Completed successfully," "Terminated by simulation control"), the total number of collisions that occurred, and the detailed collision log (`collision_log`).
*   `generate_simulation_report` opens the `simulation_report.txt` file (defined in `common.h`) for writing.
*   It writes the information in a structured format: total drones, status of each drone, total collisions, and details of each recorded collision (timestamp, drone IDs, position).
*   Finally, it determines if the figure validation "PASSED" or "FAILED" based on whether `simulation_total_collisions` is less than or equal to `MAX_ALLOWED_COLLISIONS`.
*   The report file is then closed.

---
## Output Report Format

**Simulation_report.txt:**

```txt
--- Simulation Report ---
Total Drones: 2
Drone Execution Statuses:
  Drone 0: Terminated by simulation control.
  Drone 1: Terminated by simulation control.

Total Collisions Occurred: 0

Figure Validation: PASSED
```

**Output example:**

```txt
Main: Parsed 2 drones from figures/basic_figure.fig.
Main: All 2 drone processes launched.
Main: Finished collecting data. Total updates: 12
Simulation: Processing finished. Total collisions: 0
Main: Simulation phase complete. Signaling any remaining active drones to terminate.
Main: Waiting for drone processes to terminate...
Drone 0: Terminating due to signal 15.
Drone 1: Terminating due to signal 15.
Main: All drone processes terminated.
Reporter: Simulation report generated: simulation_report.txt
```

---

## Team Contribution

| Name                | Contribution (%) | Notes                                             |
|---------------------|------------------|---------------------------------------------------|
| Rodrigo Faria       | 25%              | US263 (Collision detection) and US265 (Reporting) |
| João Miguel Ribeiro | 25%              | US261 (Initiate simulation)                        |
| João Pedro Ribeiro  | 25%              | US264 (Synchronize drone execution)                |
| Rui Félix           | 25%              | US262 (Capture and process drone movements)        |

---

## Technologies

* Language: **C**
* Features: **Processes, Pipes, Signals**
* Tools: `fork()`, `pipe()`, `kill()`, `signal()`

---

## Compilation & Execution

```bash
make
./bin/drone_simulation figures/basic_figure.fig
```

---

##   Figure Validation Criteria

A figure passes validation **only if**:

* No collisions occur throughout the simulation.
* All drones finish their scripts normally.

---




