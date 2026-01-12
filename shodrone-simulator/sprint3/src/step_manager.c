#include "step_manager.h"
#include "sim_shared.h"
#include "sim_sync.h"
#include "sim_log.h"
#include <pthread.h>
#include <stdio.h>
#include <unistd.h>
#include <errno.h>
#include <string.h>

/**
 * @brief Função da thread que gere os passos da simulação.
 * 
 * Esta função espera pela inicialização dos drones, controla o ciclo de passos da simulação,
 * sinaliza drones para avançar um passo, aguarda conclusão, e notifica o detector de colisões.
 * 
 * @param arg Ponteiro genérico para argumento (não utilizado).
 * @return NULL
 */
void* step_manager_thread_func(void* arg) {
    (void)arg;
    shared_memory_t* shm_ptr = get_shared_memory();
    sem_t* step_sem = get_step_semaphore();
    sem_t* done_sem = get_done_semaphore();
    sem_t* init_sem = get_init_semaphore();

    LOG_INFO("STEP_MANAGER", "Thread started.");

    if (!shm_ptr || !step_sem || !done_sem || !init_sem) {
        LOG_ERROR("STEP_MANAGER", "Failed to get shared resources.");
        return NULL;
    }

    LOG_INFO("STEP_MANAGER", "Waiting for controller to signal drone initialization complete...");
    sem_wait(init_sem);
    LOG_INFO("STEP_MANAGER", "Signal received. Starting simulation loop.");

    size_t num_drones = shm_ptr->meta.num_drones;

    for (size_t t = 0; t < shm_ptr->meta.total_steps; t++) {
        if (shm_ptr->meta.simulation_done) {
            LOG_WARN("STEP_MANAGER", "Simulation interrupted. Exiting step loop.");
            break;
        }

        pthread_mutex_lock(&shm_ptr->shm_mutex);
        shm_ptr->meta.current_step = t;

        size_t active_drones_count = 0;
        for (size_t i = 0; i < num_drones; i++) {
            if (shm_ptr->drones[i].pid != 0 && !shm_ptr->drones[i].has_collided && !shm_ptr->drones[i].mission_complete) {
                active_drones_count++;
            }
        }
        pthread_mutex_unlock(&shm_ptr->shm_mutex);

        LOG_INFO("STEP_MANAGER", "--- Starting Step %zu / %zu (Active Drones: %zu) ---", t, shm_ptr->meta.total_steps - 1, active_drones_count);

        if (active_drones_count == 0) {
            LOG_INFO("STEP_MANAGER", "No active drones remaining. Ending simulation.");
            break;
        }

        for (size_t i = 0; i < active_drones_count; i++) {
            if (sem_post(step_sem) == -1) {
                LOG_ERROR("STEP_MANAGER", "sem_post(step_sem) failed: %s", strerror(errno));
            }
        }

        for (size_t i = 0; i < active_drones_count; i++) {
            if (sem_wait(done_sem) == -1) {
                if (errno == EINTR) {
                     LOG_WARN("STEP_MANAGER", "sem_wait interrupted. Checking simulation status.");
                     break; 
                }
                LOG_ERROR("STEP_MANAGER", "sem_wait(done_sem) failed: %s", strerror(errno));
            }
        }

        if (shm_ptr->meta.simulation_done) {
             LOG_WARN("STEP_MANAGER", "Simulation terminated while waiting for drones.");
             break;
        }

        LOG_DEBUG("STEP_MANAGER", "Signaling collision detector.");
        pthread_mutex_lock(&shm_ptr->collision_mutex);
        pthread_cond_signal(&shm_ptr->collision_cond);
        pthread_mutex_unlock(&shm_ptr->collision_mutex);

        usleep(50000);
    }

    LOG_INFO("STEP_MANAGER", "Step loop finished. Broadcasting simulation end.");

    pthread_mutex_lock(&shm_ptr->shm_mutex);
    shm_ptr->meta.simulation_done = 1;
    pthread_mutex_unlock(&shm_ptr->shm_mutex);

    pthread_mutex_lock(&shm_ptr->collision_mutex);
    pthread_cond_broadcast(&shm_ptr->collision_cond);
    pthread_mutex_unlock(&shm_ptr->collision_mutex);

    for (size_t i = 0; i < num_drones; i++) {
        sem_post(step_sem);
    }

    LOG_INFO("STEP_MANAGER", "Thread finished.");
    return NULL;
}
