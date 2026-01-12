#ifndef REPORTER_H
#define REPORTER_H

#include "common.h"

// Function to generate the simulation report.
void generate_simulation_report(
    int num_drones,
    const char drone_final_status_descriptions[MAX_DRONES][100],
    int simulation_total_collisions,
    const CollisionLogEntry collision_log[],
    int logged_collision_count);

#endif