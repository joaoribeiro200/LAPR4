#include "collision_detector.h"
#include "sim_shared.h"  
#include "common.h"         
#include "sim_log.h"        
#include <pthread.h>
#include <signal.h>          
#include <math.h>            
#include <unistd.h>
#include <stdio.h>

#ifndef COLLISION_THRESHOLD
#define COLLISION_THRESHOLD 0.5f
#endif

/**
 * @brief Verifica se ocorreu colisão entre dois drones.
 *
 * Esta função calcula a distância entre dois drones e determina se
 * ocorreu uma colisão com base em um limiar predefinido. Se pelo menos
 * um dos drones ainda não tiver colidido, a função sinaliza o processo
 * do drone com um sinal e atualiza o estado de colisão.
 *
 * @param drone1 Ponteiro para o estado do primeiro drone.
 * @param drone2 Ponteiro para o estado do segundo drone.
 * @param current_step Etapa atual da simulação.
 * @param shm_ptr Ponteiro para a memória partilhada.
 * @return 1 se uma nova colisão foi detetada, 0 caso contrário.
 */
int check_drone_collision(drone_state_t* drone1, drone_state_t* drone2, size_t current_step, shared_memory_t* shm_ptr) {
    if (drone1->has_collided && drone2->has_collided) {
        return 0;
    }

    float dx = drone1->pos_x - drone2->pos_x;
    float dy = drone1->pos_y - drone2->pos_y;
    float dz = drone1->pos_z - drone2->pos_z;
    float distance = sqrtf(dx*dx + dy*dy + dz*dz);

    if (distance < COLLISION_THRESHOLD) {
        int new_collision_detected = 0;
        
        if (!drone1->has_collided) {
            drone1->has_collided = 1;
            new_collision_detected = 1;
            LOG_WARN("COLLISION_DETECTOR", "Drone %d (PID %d) collided at step %zu.",
                     drone1->drone_id, drone1->pid, current_step);
            if (drone1->pid > 0) {
                kill(drone1->pid, SIGUSR1);
            }
        }

        if (!drone2->has_collided) {
            drone2->has_collided = 1;
            new_collision_detected = 1;
            LOG_WARN("COLLISION_DETECTOR", "Drone %d (PID %d) collided at step %zu.",
                     drone2->drone_id, drone2->pid, current_step);
            if (drone2->pid > 0) {
                kill(drone2->pid, SIGUSR1);
            }
        }
        
        if (new_collision_detected) {
            LOG_WARN("COLLISION_DETECTOR", "COLLISION DETECTED: Drone %d and Drone %d at step %zu. Distance: %.2f.",
                     drone1->drone_id, drone2->drone_id, current_step, distance);
            shm_ptr->meta.total_collisions_detected++;
            return 1;
        }
    }
    return 0;
}

/**
 * @brief Função principal da thread de deteção de colisões.
 *
 * Esta função corre continuamente enquanto a simulação estiver ativa.
 * Ela espera por um sinal do step_manager, analisa todos os pares de drones
 * e deteta colisões. Se colisões forem encontradas, sinaliza a thread do
 * gerador de relatórios.
 *
 * @param arg Argumento não utilizado (NULL).
 * @return NULL.
 */
void* collision_detector_thread_func(void* arg) {
    (void)arg;
    shared_memory_t* shm_ptr = get_shared_memory();
    LOG_INFO("COLLISION_DETECTOR", "Thread started.");

    while (1) {
        pthread_mutex_lock(&shm_ptr->collision_mutex);
        pthread_cond_wait(&shm_ptr->collision_cond, &shm_ptr->collision_mutex);
        if (shm_ptr->meta.simulation_done) {
            pthread_mutex_unlock(&shm_ptr->collision_mutex);
            LOG_DEBUG("COLLISION_DETECTOR", "Simulation is done, exiting loop.");
            break;
        }
        
        size_t step_to_process = shm_ptr->meta.current_step;
        pthread_mutex_unlock(&shm_ptr->collision_mutex);
        LOG_DEBUG("COLLISION_DETECTOR", "Processing collisions for step %zu.", step_to_process);

        pthread_mutex_lock(&shm_ptr->shm_mutex);
        
        int collisions_in_this_step = 0;
        int num_drones = (int)shm_ptr->meta.num_drones;
        drone_state_t* drones = shm_ptr->drones;

        for (int i = 0; i < num_drones; i++) {
            for (int j = i + 1; j < num_drones; j++) {
                int collision_detected = check_drone_collision(&drones[i], &drones[j], step_to_process, shm_ptr);
                if (collision_detected) {
                    collisions_in_this_step++;
                }
            }
        }
        if (collisions_in_this_step > 0) {
            LOG_INFO("COLLISION_DETECTOR", "%d collision pair(s) detected at step %zu.",
                     collisions_in_this_step, step_to_process);
            pthread_mutex_lock(&shm_ptr->report_mutex);
            pthread_cond_signal(&shm_ptr->report_cond);
            pthread_mutex_unlock(&shm_ptr->report_mutex);
        }
        
        pthread_mutex_unlock(&shm_ptr->shm_mutex);
    }

    LOG_INFO("COLLISION_DETECTOR", "Thread finished.");
    return NULL;
}
