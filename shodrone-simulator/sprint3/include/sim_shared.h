#ifndef SIM_SHARED_H
#define SIM_SHARED_H

#include <pthread.h>
#include "common.h"
#include "sim_types.h"


typedef struct {
    sim_meta_t meta;
    drone_state_t drones[MAX_DRONES];
    pthread_mutex_t shm_mutex;
    pthread_mutex_t collision_mutex;
    pthread_cond_t collision_cond;

    pthread_mutex_t report_mutex;
    pthread_cond_t report_cond;

} shared_memory_t;

int init_shared_memory(int num_drones, int total_steps);
void cleanup_shared_memory(void);
shared_memory_t* get_shared_memory(void);

#endif // SIM_SHARED_H