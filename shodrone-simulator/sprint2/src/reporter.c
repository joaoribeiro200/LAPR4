#include "reporter.h"

void generate_simulation_report(
    int num_drones_rep,
    const char drone_final_status_descriptions_rep[MAX_DRONES][100],
    int simulation_total_collisions_rep,
    const CollisionLogEntry collision_log_rep[],
    int logged_collision_count_rep) {

    FILE *report_file = fopen(REPORT_FILENAME, "w");
    if (!report_file) {
        perror("Reporter: Error opening report file");
        return; // Or handle error more robustly
    }

    fprintf(report_file, "--- Simulation Report ---\n");
    fprintf(report_file, "Total Drones: %d\n", num_drones_rep);
    fprintf(report_file, "Drone Execution Statuses:\n");
    for (int i = 0; i < num_drones_rep; ++i) {
        fprintf(report_file, "  Drone %d: %s\n", i, drone_final_status_descriptions_rep[i]);
    }

    fprintf(report_file, "\nTotal Collisions Occurred: %d\n", simulation_total_collisions_rep);
    if (logged_collision_count_rep > 0) {
        fprintf(report_file, "Collision Details (first %d logged):\n", logged_collision_count_rep);
        for (int i = 0; i < logged_collision_count_rep; ++i) {
            fprintf(report_file, "  Collision at T=%.2f between Drone %d (at %.1f,%.1f,%.1f) and Drone %d\n",
                    collision_log_rep[i].timestamp,
                    collision_log_rep[i].drone1_id,
                    collision_log_rep[i].pos1.x, collision_log_rep[i].pos1.y, collision_log_rep[i].pos1.z,
                    collision_log_rep[i].drone2_id);
        }
    }

    bool figure_passed = (simulation_total_collisions_rep <= MAX_ALLOWED_COLLISIONS);
    fprintf(report_file, "\nFigure Validation: %s\n", figure_passed ? "PASSED" : "FAILED");
    if (!figure_passed) {
        fprintf(report_file, "Reason: Number of collisions (%d) exceeded allowed threshold (%d).\n", simulation_total_collisions_rep, MAX_ALLOWED_COLLISIONS);
    }

    fclose(report_file);
    printf("Reporter: Simulation report generated: %s\n", REPORT_FILENAME);
}