#include "common.h"
#include "drone.h"          // For its own prototype (good practice)
#include "drone_parser.h"   // For parse_drone_script

// Global variables for signal handlers in drone process
volatile sig_atomic_t sigusr1_received_flag = 0;
volatile sig_atomic_t terminate_flag = 0;
static int g_drone_id_for_handler; // To print drone ID in signal handler

// Signal handler for SIGUSR1 (collision alert)
void handle_sigusr1(int signo) {
    char msg[100];
    snprintf(msg, sizeof(msg), "Drone %d: Collision ALERTED by signal %d!\n", g_drone_id_for_handler, signo);
    write(STDOUT_FILENO, msg, strlen(msg));
    sigusr1_received_flag = 1;
}

// Signal handler for SIGTERM (termination signal from main process)
void handle_sigterm(int signo) {
    char msg[100];
    snprintf(msg, sizeof(msg), "Drone %d: Terminating due to signal %d.\n", g_drone_id_for_handler, signo);
    write(STDOUT_FILENO, msg, strlen(msg));
    terminate_flag = 1;
}

// Main function for the drone process
void drone_main(int drone_id, const char* script_filename, int pipe_write_fd) {
    g_drone_id_for_handler = drone_id;

    struct sigaction sa_usr1;
    memset(&sa_usr1, 0, sizeof(sa_usr1));
    sa_usr1.sa_handler = handle_sigusr1;
    sigfillset(&sa_usr1.sa_mask);
    sa_usr1.sa_flags = SA_RESTART;
    if (sigaction(SIGUSR1, &sa_usr1, NULL) == -1) {
        perror("Drone: sigaction SIGUSR1 failed");
        close(pipe_write_fd);
        exit(EXIT_FAILURE);
    }

    struct sigaction sa_term;
    memset(&sa_term, 0, sizeof(sa_term));
    sa_term.sa_handler = handle_sigterm;
    sigemptyset(&sa_term.sa_mask);
    sa_term.sa_flags = SA_RESTART;
    if (sigaction(SIGTERM, &sa_term, NULL) == -1) {
        perror("Drone: sigaction SIGTERM failed");
        close(pipe_write_fd);
        exit(EXIT_FAILURE);
    }

    DroneMovement movements[MAX_SCRIPT_LINES];
    // Call the separated parsing function
    int num_movements = parse_drone_script(script_filename, movements, MAX_SCRIPT_LINES);

    if (num_movements == 0) {
        fprintf(stderr, "Drone %d: No movements found in script %s or error parsing.\n", drone_id, script_filename);
        DroneDataMessage final_msg;
        final_msg.drone_id = drone_id;
        final_msg.timestamp = 0.0;
        memset(&final_msg.pos, 0, sizeof(Position));
        final_msg.is_final_update = 1;
        if(write(pipe_write_fd, &final_msg, sizeof(DroneDataMessage)) == -1) {
            perror("Drone: Error writing final empty message to pipe");
        }
        close(pipe_write_fd);
        exit(DRONE_EXIT_SUCCESS);
    }

    for (int i = 0; i < num_movements; ++i) {
        if (terminate_flag) {
            break;
        }

        DroneDataMessage msg;
        msg.drone_id = drone_id;
        msg.timestamp = movements[i].timestamp;
        msg.pos = movements[i].pos;
        msg.is_final_update = (i == num_movements - 1);

        if (write(pipe_write_fd, &msg, sizeof(DroneDataMessage)) == -1) {
            perror("Drone: Error writing to pipe");
            break;
        }
    }

    while (!terminate_flag) {
        pause();
    }

    close(pipe_write_fd);

    if (terminate_flag && sigusr1_received_flag) { // If terminated AND also got a collision alert before termination
        exit(DRONE_EXIT_TERMINATED_BY_SIM); // Prioritize termination reason
    } else if (terminate_flag) {
        exit(DRONE_EXIT_TERMINATED_BY_SIM);
    } else if (sigusr1_received_flag) {
        exit(DRONE_EXIT_COLLIDED_ALERTED);
    } else {
        exit(DRONE_EXIT_SUCCESS);
    }
}