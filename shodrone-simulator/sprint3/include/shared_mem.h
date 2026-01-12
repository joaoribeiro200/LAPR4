#ifndef SHARED_MEM_H
#define SHARED_MEM_H

#include <pthread.h>
#include <semaphore.h>
#include <sys/types.h>
#include "common.h"

typedef struct {
    size_t num_drones;
    size_t current_step;
    size_t total_steps;
    int simulation_done;
    int total_collisions_detected;
} sim_meta_t;

typedef struct {
    float wind_x, wind_y, wind_z;
} env_data_t;

typedef struct {
    pid_t pid;
    int drone_id;
    float pos_x, pos_y, pos_z;
    int has_collided;
} drone_state_t;

typedef struct {
    sim_meta_t *meta;
    env_data_t *env;
    drone_state_t *drones;
    pthread_mutex_t *shm_mutex;
    pthread_cond_t *collision_cond;
    pthread_mutex_t *collision_mutex;
    sem_t *step_sem;
    sem_t *done_sem;
    int shm_fd;
} shared_mem_ctx_t;

sim_error_t shared_mem_init(shared_mem_ctx_t *ctx, int num_drones, int total_steps);
void shared_mem_cleanup(shared_mem_ctx_t *ctx);
sim_error_t shared_mem_attach(shared_mem_ctx_t *ctx);

#endif 