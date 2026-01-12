#ifndef SIMULATION_H
#define SIMULATION_H

#include "common.h"

// Function to run the core simulation logic after data collection.
// Updates simulation_total_collisions_ptr and logged_collision_count_ptr.
// Fills collision_log_arr.
// Returns true if simulation terminated early, false otherwise.
bool run_simulation_step_by_step(
    int num_drones,
    pid_t drone_pids[MAX_DRONES],
    DroneDataMessage all_drone_updates_log[],
    int total_updates_logged,
    CollisionLogEntry collision_log_arr[],
    int *logged_collision_count_ptr,
    int *simulation_total_collisions_ptr);

// Utility: Comparison function for qsort
int compare_drone_data_messages(const void *a, const void *b);

// Utility: Calculate squared Euclidean distance
double distance_sq(Position p1, Position p2);


#endif