#include "simulation.h"

// Comparison function for qsort to sort DroneDataMessage by timestamp
int compare_drone_data_messages(const void *a, const void *b) {
    DroneDataMessage *msg_a = (DroneDataMessage *)a;
    DroneDataMessage *msg_b = (DroneDataMessage *)b;
    if (msg_a->timestamp < msg_b->timestamp) return -1;
    if (msg_a->timestamp > msg_b->timestamp) return 1;
    if (msg_a->drone_id < msg_b->drone_id) return -1;
    if (msg_a->drone_id > msg_b->drone_id) return 1;
    return 0;
}

// Calculate squared Euclidean distance
double distance_sq(Position p1, Position p2) {
    double dx = p1.x - p2.x;
    double dy = p1.y - p2.y;
    double dz = p1.z - p2.z;
    return dx*dx + dy*dy + dz*dz;
}


bool run_simulation_step_by_step(
    int num_drones_sim,
    pid_t drone_pids_sim[MAX_DRONES],
    DroneDataMessage all_drone_updates_log_sim[],
    int total_updates_logged_sim,
    CollisionLogEntry collision_log_arr_sim[],
    int *logged_collision_count_ptr_sim,
    int *simulation_total_collisions_ptr_sim) {

    Position current_drone_positions_at_timestamp[MAX_DRONES];
    bool drone_position_valid_at_timestamp[MAX_DRONES];
    bool simulation_terminated_early_flag = false;

    int k = 0;
    while (k < total_updates_logged_sim && !simulation_terminated_early_flag) {
        double current_step_timestamp = all_drone_updates_log_sim[k].timestamp;
        // printf("Simulation: Processing timestamp %.2f\n", current_step_timestamp);

        for (int i = 0; i < num_drones_sim; ++i) {
            drone_position_valid_at_timestamp[i] = false; // Reset for current step
        }

        int temp_k = k;
        while (temp_k < total_updates_logged_sim && all_drone_updates_log_sim[temp_k].timestamp == current_step_timestamp) {
            DroneDataMessage current_msg = all_drone_updates_log_sim[temp_k];
            if(current_msg.drone_id >=0 && current_msg.drone_id < num_drones_sim) {
                current_drone_positions_at_timestamp[current_msg.drone_id] = current_msg.pos;
                drone_position_valid_at_timestamp[current_msg.drone_id] = true;
            }
            temp_k++;
        }
        k = temp_k;

        for (int i = 0; i < num_drones_sim; ++i) {
            if (!drone_position_valid_at_timestamp[i]) continue;
            for (int j = i + 1; j < num_drones_sim; ++j) {
                if (!drone_position_valid_at_timestamp[j]) continue;

                if (distance_sq(current_drone_positions_at_timestamp[i], current_drone_positions_at_timestamp[j]) < (COLLISION_DISTANCE_THRESHOLD * COLLISION_DISTANCE_THRESHOLD)) {
                    (*simulation_total_collisions_ptr_sim)++;
                    printf("Simulation: Collision DETECTED between drone %d and drone %d at timestamp %.2f, pos (%.1f,%.1f,%.1f) vs (%.1f,%.1f,%.1f)\n",
                           i, j, current_step_timestamp,
                           current_drone_positions_at_timestamp[i].x, current_drone_positions_at_timestamp[i].y, current_drone_positions_at_timestamp[i].z,
                           current_drone_positions_at_timestamp[j].x, current_drone_positions_at_timestamp[j].y, current_drone_positions_at_timestamp[j].z);

                    if (*logged_collision_count_ptr_sim < MAX_COLLISION_LOG_ENTRIES) {
                        collision_log_arr_sim[*logged_collision_count_ptr_sim].timestamp = current_step_timestamp;
                        collision_log_arr_sim[*logged_collision_count_ptr_sim].pos1 = current_drone_positions_at_timestamp[i];
                        collision_log_arr_sim[*logged_collision_count_ptr_sim].drone1_id = i;
                        collision_log_arr_sim[*logged_collision_count_ptr_sim].drone2_id = j;
                        (*logged_collision_count_ptr_sim)++;
                    }

                    if (drone_pids_sim[i] > 0) kill(drone_pids_sim[i], SIGUSR1);
                    if (drone_pids_sim[j] > 0) kill(drone_pids_sim[j], SIGUSR1);

                    if (*simulation_total_collisions_ptr_sim > MAX_ALLOWED_COLLISIONS) {
                        printf("Simulation: Maximum allowed collisions (%d) exceeded. Terminating simulation.\n", MAX_ALLOWED_COLLISIONS);
                        simulation_terminated_early_flag = true;
                        for (int d = 0; d < num_drones_sim; ++d) {
                            if (drone_pids_sim[d] > 0) {
                                kill(drone_pids_sim[d], SIGTERM);
                            }
                        }
                        break;
                    }
                }
            }
            if (simulation_terminated_early_flag) break;
        }
    }
    printf("Simulation: Processing finished. Total collisions: %d\n", *simulation_total_collisions_ptr_sim);
    return simulation_terminated_early_flag;
}