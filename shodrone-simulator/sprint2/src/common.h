#ifndef COMMON_H
#define COMMON_H

// Define POSIX source to ensure all features are available (like SA_RESTART)
// This must be defined BEFORE any system headers are included.
#ifndef _POSIX_C_SOURCE
#define _POSIX_C_SOURCE 200809L
#endif

#ifndef _XOPEN_SOURCE
#define _XOPEN_SOURCE 700 // For broader POSIX compliance if needed
#endif


#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <sys/types.h> // For pid_t, etc.
#include <sys/wait.h>  // For waitpid
#include <signal.h>    // For kill, sigaction, sigfillset, SA_RESTART etc.
#include <math.h>      // For sqrt in distance calculation
#include <stdbool.h>   // For bool type

#define MAX_DRONES 10
#define MAX_SCRIPT_LINES 100
#define MAX_FILENAME_LEN 100
#define REPORT_FILENAME "simulation_report.txt"
#define FIG_FILE_DEFAULT "figure.fig"

// For collision detection
#define COLLISION_DISTANCE_THRESHOLD 0.1 // Drones closer than this are colliding

// For US263: early termination if collisions exceed a predefined threshold
#define MAX_ALLOWED_COLLISIONS 0 // Terminate on the first collision for simplicity

// Exit codes for drone processes
#define DRONE_EXIT_SUCCESS 0
#define DRONE_EXIT_COLLIDED_ALERTED 1 // Received SIGUSR1
#define DRONE_EXIT_TERMINATED_BY_SIM 2 // Received SIGTERM

typedef struct {
    double x, y, z;
} Position;

// Represents a single line from a drone movement script
typedef struct {
    double timestamp;
    Position pos;
} DroneMovement;

// Message from drone to main process
typedef struct {
    int drone_id;
    double timestamp;
    Position pos;
    int is_final_update; // 1 if this is the last update from this drone, 0 otherwise
} DroneDataMessage;

// For storing collision info in the main process for the report
typedef struct {
    double timestamp;
    Position pos1; // Position of first drone in collision
    int drone1_id;
    int drone2_id;
} CollisionLogEntry;

#define MAX_COLLISION_LOG_ENTRIES (MAX_DRONES * MAX_DRONES * MAX_SCRIPT_LINES) // A generous upper bound

#endif