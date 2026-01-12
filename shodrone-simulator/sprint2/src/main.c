#include "common.h"
#include "figure_parser.h"
#include "simulation.h"
#include "reporter.h"
#include "drone.h" // For drone_main prototype
#include "drone_matrix.h"
// Global data structures remain here for main's orchestration role
int num_drones = 0;
char drone_scripts[MAX_DRONES][MAX_FILENAME_LEN];
pid_t drone_pids[MAX_DRONES];
int pipes_to_main[MAX_DRONES][2]; // pipes_to_main[i][0] is read end for main

DroneDataMessage all_drone_updates_log[MAX_DRONES * MAX_SCRIPT_LINES];
int total_updates_logged = 0;

CollisionLogEntry collision_log[MAX_COLLISION_LOG_ENTRIES];
int logged_collision_count = 0;
int simulation_total_collisions = 0;

char drone_final_status_descriptions[MAX_DRONES][100];


int main(int argc, char *argv[]) {
    const char* figure_filename_main = FIG_FILE_DEFAULT;
    if (argc > 1) {
        figure_filename_main = argv[1];
    }

    // Parse figure file
    if (parse_figure_file(figure_filename_main, &num_drones, drone_scripts) == -1) {
        fprintf(stderr, "Main: Failed to parse figure file %s. Exiting.\n", figure_filename_main);
        return EXIT_FAILURE;
    }
    printf("Main: Parsed %d drones from %s.\n", num_drones, figure_filename_main);

    // Create pipes
    for (int i = 0; i < num_drones; ++i) {
        if (pipe(pipes_to_main[i]) == -1) {
            perror("Main: Error creating pipe");
            // Proper cleanup would involve terminating already started children and closing pipes
            return EXIT_FAILURE;
        }
    }

    // Fork drone processes
    for (int i = 0; i < num_drones; ++i) {
        pid_t pid = fork();
        if (pid == -1) {
            perror("Main: Error forking drone process");
            // Proper cleanup would involve terminating already started children and closing pipes
            return EXIT_FAILURE;
        } else if (pid == 0) { // Child process (Drone)
            close(pipes_to_main[i][0]); // Drone closes read end of its pipe
            // Drones should close pipes they don't use from other drones
            for (int j = 0; j < num_drones; ++j) {
                if (i != j) {
                    close(pipes_to_main[j][0]);
                    close(pipes_to_main[j][1]);
                }
            }
            // Call drone_main using the prototype from drone.h
            drone_main(i, drone_scripts[i], pipes_to_main[i][1]);
            // drone_main should exit, so this line is not reached in normal child execution
            exit(EXIT_FAILURE); // Should not happen
        } else { // Parent process
            drone_pids[i] = pid;
            close(pipes_to_main[i][1]); // Parent closes write end of pipe from drone i
        }
    }
    printf("Main: All %d drone processes launched.\n", num_drones);

    // Collect data from drones
    int active_drone_pipes = num_drones;
    bool drone_pipe_open[MAX_DRONES];
    for(int i=0; i<num_drones; ++i) drone_pipe_open[i] = true;

    while (active_drone_pipes > 0 && total_updates_logged < (MAX_DRONES * MAX_SCRIPT_LINES) ) {
        // Simple round-robin read attempt
        // bool data_read_this_round = false; // Not strictly needed for blocking read logic's termination
        for (int i = 0; i < num_drones; ++i) {
            if (drone_pipe_open[i]) {
                DroneDataMessage msg;
                ssize_t bytes_read = read(pipes_to_main[i][0], &msg, sizeof(DroneDataMessage));

                if (bytes_read > 0) {
                    all_drone_updates_log[total_updates_logged++] = msg;
                    // data_read_this_round = true;
                    if (msg.is_final_update) {
                        // printf("Main: Received final update from drone %d. Closing its read pipe.\n", msg.drone_id); // Debug
                        close(pipes_to_main[i][0]); // Main closes its read end for this drone
                        drone_pipe_open[i] = false;
                        active_drone_pipes--;
                    }
                } else if (bytes_read == 0) { // Pipe closed by drone (EOF)
                    // printf("Main: Pipe for drone %d closed by drone (EOF). Closing its read pipe.\n", i); // Debug
                    // Ensure it's closed if not already, though drone should have closed write end for EOF
                    if (drone_pipe_open[i]) { // Avoid double close error
                        close(pipes_to_main[i][0]);
                        drone_pipe_open[i] = false;
                        active_drone_pipes--;
                    }
                } else { // bytes_read < 0 (error)
                    // perror("Main: Error reading from drone pipe"); // Can be noisy
                    // printf("Main: Error reading from pipe for drone %d. Closing its read pipe.\n", i); // Debug
                    if (drone_pipe_open[i]) { // Avoid double close error
                        close(pipes_to_main[i][0]);
                        drone_pipe_open[i] = false;
                        active_drone_pipes--;
                    }
                }
            }
        }
    }
    printf("Main: Finished collecting data. Total updates: %d\n", total_updates_logged);

    // Sort all collected updates by timestamp
    qsort(all_drone_updates_log, total_updates_logged, sizeof(DroneDataMessage), compare_drone_data_messages);

    // Run simulation
    bool simulation_was_terminated_early = run_simulation_step_by_step(
        num_drones,
        drone_pids,
        all_drone_updates_log,
        total_updates_logged,
        collision_log,
        &logged_collision_count,
        &simulation_total_collisions);



DroneMatrix matrix;
drone_matrix_init(&matrix);
drone_matrix_build(&matrix, all_drone_updates_log, total_updates_logged);

    // If simulation didn't terminate drones early due to collisions (e.g. max collisions reached),
    // and drones are likely waiting in pause(), signal them to terminate now.
    if (!simulation_was_terminated_early) {
        printf("Main: Simulation phase complete. Signaling any remaining active drones to terminate.\n");
        for (int i = 0; i < num_drones; ++i) {
            if (drone_pids[i] > 0) { // If PID is valid (was forked)
                if (kill(drone_pids[i], 0) == 0) {
                   // printf("Main: Sending SIGTERM to drone %d (PID %d)\n", i, drone_pids[i]); // Debug
                   kill(drone_pids[i], SIGTERM);
                } else {
                   // Process might have already exited for some other reason, or PID is invalid.
                   // perror("Main: Could not check/signal drone process (already exited or error?)"); // Debug
                }
            }
        }
    }


    // Wait for all drone processes to terminate and collect status
    printf("Main: Waiting for drone processes to terminate...\n");
    for (int i = 0; i < num_drones; ++i) {
        int status;
        if (drone_pids[i] > 0) { // Check if we have a PID to wait for
            if (waitpid(drone_pids[i], &status, 0) == -1) {
                // perror("Main: waitpid error"); // For debugging
                snprintf(drone_final_status_descriptions[i], 100, "Error waiting for drone.");
            } else {
                if (WIFEXITED(status)) {
                    int exit_status = WEXITSTATUS(status);
                    if (exit_status == DRONE_EXIT_SUCCESS) {
                        snprintf(drone_final_status_descriptions[i], 100, "Completed script successfully.");
                    } else if (exit_status == DRONE_EXIT_COLLIDED_ALERTED) {
                        snprintf(drone_final_status_descriptions[i], 100, "Completed script, was alerted of collision.");
                    } else if (exit_status == DRONE_EXIT_TERMINATED_BY_SIM) {
                        snprintf(drone_final_status_descriptions[i], 100, "Terminated by simulation control.");
                    } else {
                        snprintf(drone_final_status_descriptions[i], 100, "Exited with status %d.", exit_status);
                    }
                } else if (WIFSIGNALED(status)) {
                    snprintf(drone_final_status_descriptions[i], 100, "Terminated by signal %d.", WTERMSIG(status));
                } else {
                    snprintf(drone_final_status_descriptions[i], 100, "Exited with unknown status.");
                }
            }
        } else {
             snprintf(drone_final_status_descriptions[i], 100, "PID not recorded or invalid.");
        }
    }
    printf("Main: All drone processes terminated.\n");


    // Generate Simulation Report
    generate_simulation_report(
        num_drones,
        drone_final_status_descriptions,
        simulation_total_collisions,
        collision_log,
        logged_collision_count);

    return EXIT_SUCCESS;
}