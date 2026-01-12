#include "report_generator.h"
#include "sim_shared.h"
#include "common.h"
#include "sim_log.h"
#include <pthread.h>
#include <unistd.h> 
#include <stdio.h>  
#include <time.h>   

#ifndef REPORT_INTERVAL_SECONDS
#define REPORT_INTERVAL_SECONDS 1
#endif

/**
 * @brief Conta o número de drones ainda ativos (não colidiram).
 *
 * @param shm_ptr Ponteiro para a memória partilhada.
 * @return Número de drones ativos.
 */
static size_t count_active_drones(shared_memory_t* shm_ptr) {
    size_t active_drones = 0;
    for (size_t i = 0; i < shm_ptr->meta.num_drones; ++i) {
        if (shm_ptr->drones[i].pid != 0 && !shm_ptr->drones[i].has_collided) {
            active_drones++;
        }
    }
    return active_drones;
}

/**
 * @brief Gera e imprime um relatório periódico do estado da simulação.
 *
 * Inclui passo atual, número de drones ativos e colisões detetadas.
 *
 * @param shm_ptr Ponteiro para a memória partilhada.
 */
static void generate_periodic_report(shared_memory_t* shm_ptr) {
    size_t current_s = shm_ptr->meta.current_step;
    size_t total_s = shm_ptr->meta.total_steps;
    int num_coll = shm_ptr->meta.total_collisions_detected;
    size_t active_drones = count_active_drones(shm_ptr);

    LOG_INFO("REPORT", "===== Simulation Report (Step: %zu/%zu) =====", current_s, total_s);
    LOG_INFO("REPORT", "Active Drones: %zu of %zu", active_drones, shm_ptr->meta.num_drones);
    LOG_INFO("REPORT", "Total Collision Pairs Detected: %d", num_coll);
    LOG_INFO("REPORT", "==================================================");
}

/**
 * @brief Gera o relatório final da simulação e grava num ficheiro.
 *
 * Inclui o estado final de cada drone, número de colisões, e resultado geral.
 *
 * @param shm_ptr Ponteiro para a memória partilhada.
 */
static void generate_final_report(shared_memory_t* shm_ptr) {
    LOG_INFO("REPORT", "========== Final Simulation Report ==========");
    LOG_INFO("REPORT", "Simulation Completed at Step: %zu of %zu", 
             shm_ptr->meta.current_step, shm_ptr->meta.total_steps);
    size_t final_active_drones = count_active_drones(shm_ptr);
    LOG_INFO("REPORT", "Active Drones at End: %zu of %zu", 
             final_active_drones, shm_ptr->meta.num_drones);
    LOG_INFO("REPORT", "Total Collision Pairs Detected: %d", 
             shm_ptr->meta.total_collisions_detected);

    const char* result = (shm_ptr->meta.total_collisions_detected == 0) ? "PASS" : "FAIL";
    LOG_INFO("REPORT", "Simulation Result: %s", result);
    LOG_INFO("REPORT", "================================================");

    FILE* report_file = fopen("simulation_report.txt", "w");
    if (report_file) {
        fprintf(report_file, "========== Final Simulation Report ==========\n");
        fprintf(report_file, "Simulation Completed at Step: %zu of %zu\n", 
                shm_ptr->meta.current_step, shm_ptr->meta.total_steps);
        fprintf(report_file, "Total Drones: %zu\n", shm_ptr->meta.num_drones);
        fprintf(report_file, "Active Drones at End: %zu\n", final_active_drones);

        fprintf(report_file, "\n--- Drone Execution Statuses ---\n");
        for (size_t i = 0; i < shm_ptr->meta.num_drones; i++) {
            const char* status;
            if (shm_ptr->drones[i].has_collided) {
                status = "COLLIDED";
            } else if (shm_ptr->drones[i].mission_complete) {
                status = "MISSION_COMPLETE";
            } else {
                status = "INCOMPLETE";
            }
            fprintf(report_file, "Drone %zu: %s (PID: %d, Final Pos: %.2f,%.2f,%.2f)\n",
                    i, status, shm_ptr->drones[i].pid,
                    shm_ptr->drones[i].pos_x, shm_ptr->drones[i].pos_y, shm_ptr->drones[i].pos_z);
        }

        fprintf(report_file, "\n--- Collision Events ---\n");
        fprintf(report_file, "Total Collision Pairs Detected: %d\n", 
                shm_ptr->meta.total_collisions_detected);

        fprintf(report_file, "\n--- Final Validation Result ---\n");
        fprintf(report_file, "Result: %s\n", result);
        if (shm_ptr->meta.total_collisions_detected == 0) {
            fprintf(report_file, "All drones completed their missions without collisions.\n");
        } else {
            fprintf(report_file, "Simulation failed due to %d collision event(s).\n",
                    shm_ptr->meta.total_collisions_detected);
        }
        fprintf(report_file, "================================================\n");

        fclose(report_file);
        LOG_INFO("REPORT", "Final report saved to simulation_report.txt");
    } else {
        LOG_ERROR("REPORT", "Failed to save report to file");
    }
}

/**
 * @brief Função da thread de geração de relatórios.
 *
 * Gera relatórios periódicos a intervalos definidos ou quando notificações
 * de colisão são recebidas. Ao terminar a simulação, gera um relatório final.
 *
 * @param arg Argumento passado à thread (não utilizado).
 * @return Sempre NULL.
 */
void* report_generator_thread_func(void* arg) {
    (void)arg;
    shared_memory_t* shm_ptr = get_shared_memory();
    LOG_INFO("REPORT_GENERATOR", "Thread started.");

    while (!shm_ptr->meta.simulation_done) {
        pthread_mutex_lock(&shm_ptr->report_mutex);

        struct timespec timeout;
        clock_gettime(CLOCK_REALTIME, &timeout);
        timeout.tv_sec += REPORT_INTERVAL_SECONDS;

        int result = pthread_cond_timedwait(&shm_ptr->report_cond, &shm_ptr->report_mutex, &timeout);

        if (shm_ptr->meta.simulation_done) {
            pthread_mutex_unlock(&shm_ptr->report_mutex);
            break;
        }

        if (result == 0) {
            LOG_DEBUG("REPORT_GENERATOR", "Collision notification received, generating immediate report.");
        } else {
            LOG_DEBUG("REPORT_GENERATOR", "Periodic report interval reached.");
        }

        pthread_mutex_unlock(&shm_ptr->report_mutex);

        pthread_mutex_lock(&shm_ptr->shm_mutex);
        generate_periodic_report(shm_ptr);
        pthread_mutex_unlock(&shm_ptr->shm_mutex);
    }

    pthread_mutex_lock(&shm_ptr->shm_mutex);
    generate_final_report(shm_ptr);
    pthread_mutex_unlock(&shm_ptr->shm_mutex);

    LOG_INFO("REPORT_GENERATOR", "Thread finished.");
    return NULL;
}
