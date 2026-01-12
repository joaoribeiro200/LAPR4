#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <fcntl.h>
#include <sys/mman.h>
#include <semaphore.h>
#include <pthread.h>
#include <signal.h>
#include <string.h>
#include "sim_log.h"
#include "sim_shared.h"
#include "sim_sync.h"
#include "common.h"

#define MAX_MOVES 128

typedef struct {
    float timestamp;
    float x, y, z;
} drone_move_t;

static int g_drone_id = -1;
static shared_memory_t* g_shm_ptr = NULL;

int read_drone_moves(const char* filename, drone_move_t* moves, int max_moves) {
    FILE* f = fopen(filename, "r");
    if (!f) {
        perror("Failed to open drone script file");
        return -1;
    }
    int count = 0;
    char line[128];
    while (fgets(line, sizeof(line), f) && count < max_moves) {

        if (line[0] == '#' || line[0] == '\n' || strlen(line) < 5) continue;
        
        if (sscanf(line, "%f;%f;%f;%f", &moves[count].timestamp, &moves[count].x, &moves[count].y, &moves[count].z) == 4) {
            count++;
        }
    }
    fclose(f);
    return count;
}

static void handle_sigusr1(int signo, siginfo_t *info, void *context) {
    (void)signo; (void)info; (void)context;
    
    long current_step = -1;
    if (g_shm_ptr) {
        current_step = (long)g_shm_ptr->meta.current_step;
    }

    printf("[Drone %d] Received SIGUSR1 at step %ld -> EXITING DUE TO COLLISION.\n",
           g_drone_id,
           current_step);
           
    _exit(EXIT_SUCCESS); 
}

void drone_main(int id, const char* script_filename) {

    g_drone_id = id;
    printf("[Drone %d] Starting with PID %d. Script: %s\n", g_drone_id, getpid(), script_filename);

    g_shm_ptr = get_shared_memory();
    if (!g_shm_ptr) {
        fprintf(stderr, "[Drone %d] Error: Failed to get shared memory pointer.\n", g_drone_id);
        _exit(EXIT_FAILURE);
    }

    sem_t *step_sem = get_step_semaphore();
    sem_t *done_sem = get_done_semaphore();
    if (step_sem == SEM_FAILED || done_sem == SEM_FAILED) {
        fprintf(stderr, "[Drone %d] Error: Failed to get semaphores.\n", g_drone_id);
        _exit(EXIT_FAILURE);
    }
    
    struct sigaction sa;
    memset(&sa, 0, sizeof(sa));
    sa.sa_sigaction = handle_sigusr1;
    sa.sa_flags = SA_SIGINFO;
    sigemptyset(&sa.sa_mask);

    if (sigaction(SIGUSR1, &sa, NULL) == -1) {
        perror("Failed to set up signal handler for SIGUSR1");
        _exit(EXIT_FAILURE);
    }

drone_move_t moves[MAX_MOVES];
    int num_moves = read_drone_moves(script_filename, moves, MAX_MOVES);

    if (num_moves <= 0) {
        fprintf(stderr, "[Drone %d] CRITICAL ERROR: Failed to read any moves from %s. Exiting.\n", g_drone_id, script_filename);
        _exit(EXIT_FAILURE);
    } else {
        printf("[Drone %d] Successfully read %d moves from script.\n", g_drone_id, num_moves);
    }

    for (size_t t = 0; t < g_shm_ptr->meta.total_steps; t++) {
        sem_wait(step_sem);

        if (g_shm_ptr->meta.simulation_done) {
            break;
        }

        int move_idx = -1;
        for (int m = 0; m < num_moves; m++) {
            if (moves[m].timestamp <= (float)t) {
                move_idx = m;
            } else {
                break;
            }
        }
        
        float x = (move_idx != -1) ? moves[move_idx].x : 0.0f;
        float y = (move_idx != -1) ? moves[move_idx].y : 0.0f;
        float z = (move_idx != -1) ? moves[move_idx].z : 0.0f;
        float timestamp = (float)t;

        printf("[Drone %d] Step %zu: move_idx=%d -> Pos=(%.2f, %.2f, %.2f)\n", 
               g_drone_id, t, move_idx, x, y, z);

        pthread_mutex_lock(&g_shm_ptr->shm_mutex);
        g_shm_ptr->drones[g_drone_id].pos_x = x;
        g_shm_ptr->drones[g_drone_id].pos_y = y;
        g_shm_ptr->drones[g_drone_id].pos_z = z;
        g_shm_ptr->drones[g_drone_id].timestamp = timestamp;
        pthread_mutex_unlock(&g_shm_ptr->shm_mutex);

        sem_post(done_sem);
        usleep(10000);
    }

    printf("[Drone %d] Mission finished. Marking as complete and exiting.\n", g_drone_id);

    pthread_mutex_lock(&g_shm_ptr->shm_mutex);
    g_shm_ptr->drones[g_drone_id].mission_complete = 1;
    pthread_mutex_unlock(&g_shm_ptr->shm_mutex);

    _exit(EXIT_SUCCESS);
}