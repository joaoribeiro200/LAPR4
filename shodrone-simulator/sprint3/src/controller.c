#include <stdio.h>
#include <stdlib.h>
#include <fcntl.h>
#include <sys/mman.h>
#include <unistd.h>
#include <string.h>
#include <sys/wait.h>
#include <math.h>
#include "sim_shared.h"
#include "sim_sync.h"
#include "sim_signals.h"
#include "sim_drone.h"
#include "sim_log.h"
#include "collision_detector.h"
#include "report_generator.h"
#include "step_manager.h"
#include "sim_sync.h"

#define MAX_DRONES 16
#define MAX_SCRIPT_PATH 128

/**
 * @brief Lê um arquivo .fig e extrai o número de drones e os caminhos dos scripts.
 * 
 * @param fig_filename Caminho para o arquivo .fig
 * @param drones_n Ponteiro para armazenar o número de drones encontrados
 * @param drone_scripts Matriz para armazenar os caminhos dos scripts dos drones
 * @return int 0 em caso de sucesso, -1 em caso de falha
 */
int parse_fig(const char* fig_filename, int* drones_n, char drone_scripts[MAX_DRONES][MAX_SCRIPT_PATH]) {
    FILE* f = fopen(fig_filename, "r");
    if (!f) return -1;
    char line[256];
    *drones_n = 0;
    while (fgets(line, sizeof(line), f)) {
        if (strncmp(line, "NUM_DRONES:", 11) == 0) {
            *drones_n = atoi(line + 11);
        } else if (strncmp(line, "DRONE_", 6) == 0) {
            int id;
            char script[MAX_SCRIPT_PATH];
            if (sscanf(line, "DRONE_%d_SCRIPT: %127s", &id, script) == 2) {
                strncpy(drone_scripts[id], script, MAX_SCRIPT_PATH);
            }
        }
    }
    fclose(f);
    return 0;
}

/**
 * @brief Obtém o maior timestamp de um arquivo .dms
 * 
 * @param filename Caminho do arquivo .dms
 * @return float Maior timestamp encontrado
 */
float get_max_timestamp(const char* filename) {
    FILE* f = fopen(filename, "r");
    if (!f) return 0.0f;
    char line[256];
    float max_ts = 0.0f;
    while (fgets(line, sizeof(line), f)) {
        if (line[0] == '#' || strlen(line) < 3) continue;
        float ts;
        if (sscanf(line, "%f;", &ts) == 1) {
            if (ts > max_ts) max_ts = ts;
        }
    }
    fclose(f);
    return max_ts;
}

/**
 * @brief Função principal do controlador da simulação.
 * 
 * @param argc Número de argumentos da linha de comando
 * @param argv Vetor de strings com os argumentos
 * @return int Código de saída da aplicação (EXIT_SUCCESS ou EXIT_FAILURE)
 */
int main(int argc, char* argv[]) {
    set_log_level(LOG_DEBUG);
    set_log_level(LOG_INFO);

    if (argc < 2) {
        fprintf(stderr, "Usage: %s <figure.fig>\n", argv[0]);
        return EXIT_FAILURE;
    }

    if (init_signal_handlers() != 0) {
        fprintf(stderr, "Failed to initialize signal handlers\n");
        return EXIT_FAILURE;
    }

    int drones_n = 0;
    char drone_scripts[MAX_DRONES][MAX_SCRIPT_PATH];

    if (parse_fig(argv[1], &drones_n, drone_scripts) != 0 || drones_n <= 0) {
        fprintf(stderr, "Failed to parse .fig file or invalid drone count\n");
        return EXIT_FAILURE;
    }

    float max_ts = 0.0f;
    for (int i = 0; i < drones_n; i++) {
        float ts = get_max_timestamp(drone_scripts[i]);
        if (ts > max_ts) max_ts = ts;
    }
    int steps = (int)ceilf(max_ts) + 1;

    printf("[INFO] Inferred steps from scripts: %d\n", steps);

    if (init_shared_memory(drones_n, steps) != 0) {
        fprintf(stderr, "Failed to initialize shared memory\n");
        return EXIT_FAILURE;
    }

    if (init_semaphores() != 0) {
        fprintf(stderr, "Failed to initialize semaphores\n");
        return EXIT_FAILURE;
    }

    pthread_t step_thread, collision_thread, report_thread;

    if (pthread_create(&step_thread, NULL, step_manager_thread_func, NULL) != 0) {
        perror("Failed to create step manager thread");
        LOG_ERROR("MAIN", "Failed to create step manager thread.");
        cleanup_semaphores();
        cleanup_shared_memory();
        return EXIT_FAILURE;
    }

    if (pthread_create(&collision_thread, NULL, collision_detector_thread_func, NULL) != 0) {
        perror("Failed to create collision detection thread");
        LOG_ERROR("MAIN", "Failed to create collision detection thread.");
        shared_memory_t* local_shm_ptr = get_shared_memory();
        if(local_shm_ptr) {
            pthread_mutex_lock(&local_shm_ptr->shm_mutex);
            local_shm_ptr->meta.simulation_done = 1;
            pthread_mutex_unlock(&local_shm_ptr->shm_mutex);
            pthread_cond_broadcast(&local_shm_ptr->collision_cond);
        }
        pthread_join(step_thread, NULL);
        cleanup_semaphores();
        cleanup_shared_memory();
        return EXIT_FAILURE;
    }

    if (pthread_create(&report_thread, NULL, report_generator_thread_func, NULL) != 0) {
        perror("Failed to create report generation thread");
        LOG_ERROR("MAIN", "Failed to create report generation thread.");
        shared_memory_t* local_shm_ptr = get_shared_memory();
        if(local_shm_ptr) {
            pthread_mutex_lock(&local_shm_ptr->shm_mutex);
            local_shm_ptr->meta.simulation_done = 1;
            pthread_mutex_unlock(&local_shm_ptr->shm_mutex);
            pthread_cond_broadcast(&local_shm_ptr->collision_cond);
        }
        pthread_join(step_thread, NULL);
        pthread_join(collision_thread, NULL);
        cleanup_semaphores();
        cleanup_shared_memory();
        return EXIT_FAILURE;
    }

    shared_memory_t* shm = get_shared_memory();
    for (int i = 0; i < drones_n; i++) {
        pid_t pid = fork();
        if (pid == -1) {
            perror("Failed to fork drone process");
            LOG_ERROR("MAIN", "Drone creation failed. Cleaning up...");

            pthread_mutex_lock(&shm->shm_mutex);
            shm->meta.simulation_done = 1;
            pthread_mutex_unlock(&shm->shm_mutex);
            pthread_cond_broadcast(&shm->collision_cond);

            for (int j = 0; j < i; j++) {
                kill(shm->drones[j].pid, SIGTERM);
                waitpid(shm->drones[j].pid, NULL, 0);
            }

            pthread_join(step_thread, NULL);
            pthread_join(collision_thread, NULL);
            pthread_join(report_thread, NULL);

            cleanup_semaphores();
            cleanup_shared_memory();
            cleanup_signal_handlers();

            return EXIT_FAILURE;
        }
        if (pid == 0) { 
            drone_main(i, drone_scripts[i]);
            _exit(EXIT_SUCCESS); 
        } else { 
            pthread_mutex_lock(&shm->shm_mutex);
            shm->drones[i].pid = pid;
            shm->drones[i].drone_id = i;
            pthread_mutex_unlock(&shm->shm_mutex);
        }
    }

    LOG_INFO("CONTROLLER", "All drone processes created. Signaling simulation to start.");
    sem_t* init_sem = get_init_semaphore();
    sem_post(init_sem);

    pthread_join(step_thread, NULL);
    pthread_join(collision_thread, NULL);
    pthread_join(report_thread, NULL);
    
    for (int i = 0; i < drones_n; i++) {
        wait(NULL);
    }

    cleanup_shared_memory();
    cleanup_semaphores();
    cleanup_signal_handlers();

    return EXIT_SUCCESS;
}
