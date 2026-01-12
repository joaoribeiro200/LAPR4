#ifndef COLLISION_DETECTOR_H
#define COLLISION_DETECTOR_H

#include "sim_shared.h"
#include <stddef.h>     

// Thread function for collision detection
void* collision_detector_thread_func(void* arg);

int check_drone_collision(drone_state_t* drone1, drone_state_t* drone2, size_t current_step, shared_memory_t* shm_ptr);


#endif // COLLISION_DETECTOR_H