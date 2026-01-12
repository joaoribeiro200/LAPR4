#ifndef SIM_TYPES_H
#define SIM_TYPES_H

#include <sys/types.h> 
#include <stddef.h>   

typedef struct {
    size_t num_drones;
    size_t total_steps;
    size_t current_step;
    int simulation_done;
    int total_collisions_detected;
} sim_meta_t;


typedef struct {
    int drone_id;
    pid_t pid;
    float pos_x, pos_y, pos_z;
    float timestamp;
    int has_collided;
    int mission_complete; 
} drone_state_t;

#endif // SIM_TYPES_H