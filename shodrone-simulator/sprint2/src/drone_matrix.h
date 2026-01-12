#ifndef DRONE_MATRIX_H
#define DRONE_MATRIX_H

#include "common.h"
#include <stdbool.h>

// Holds unique timestamps and mapping
typedef struct {
    double timestamps[MAX_DRONES * MAX_SCRIPT_LINES];
    int count;
} TimestampIndex;

// The 3D matrix: [time][drone]
typedef struct {
    Position positions[MAX_DRONES * MAX_SCRIPT_LINES][MAX_DRONES];
    bool valid[MAX_DRONES * MAX_SCRIPT_LINES][MAX_DRONES];
    TimestampIndex tindex;
} DroneMatrix;

// Initialize the matrix
void drone_matrix_init(DroneMatrix* matrix);

// Build the matrix from updates
void drone_matrix_build(DroneMatrix* matrix, DroneDataMessage* updates, int num_updates);

// Find the timestep index for a timestamp
int drone_matrix_find_time_idx(const DroneMatrix* matrix, double timestamp);

#endif