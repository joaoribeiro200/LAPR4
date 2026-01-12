#include <stdio.h>
#include <stdlib.h>
#include <fcntl.h>
#include <semaphore.h>
#include <errno.h>
#include <string.h>
#include "sim_sync.h"
#include "sim_log.h"

static sem_t* g_step_sem = NULL;
static sem_t* g_done_sem = NULL;
static sem_t* g_init_sem = NULL;

/**
 * @brief Inicializa os semáforos usados na sincronização.
 * 
 * @return 0 em sucesso, -1 em caso de erro.
 */
int init_semaphores(void) {
    LOG_INFO("SYNC", "Initializing semaphores");

    sem_unlink(STEP_SEM_NAME);
    sem_unlink(DONE_SEM_NAME);
    sem_unlink(INIT_SEM_NAME);

    g_step_sem = sem_open(STEP_SEM_NAME, O_CREAT, 0666, 0);
    g_done_sem = sem_open(DONE_SEM_NAME, O_CREAT, 0666, 0);
    g_init_sem = sem_open(INIT_SEM_NAME, O_CREAT, 0666, 0);

    if (g_step_sem == SEM_FAILED || g_done_sem == SEM_FAILED || g_init_sem == SEM_FAILED) {
        LOG_ERROR("SYNC", "Failed to create semaphores: %s", strerror(errno));
        return -1;
    }
    LOG_DEBUG("SYNC", "Semaphores created successfully");

    return 0;
}

/**
 * @brief Realiza a limpeza dos semáforos usados na sincronização.
 */
void cleanup_semaphores(void) {
    LOG_INFO("SYNC", "Cleaning up semaphores");
    if (g_step_sem != NULL) {
        sem_close(g_step_sem);
        sem_unlink(STEP_SEM_NAME);
        g_step_sem = NULL;
    }
    if (g_done_sem != NULL) {
        sem_close(g_done_sem);
        sem_unlink(DONE_SEM_NAME);
        g_done_sem = NULL;
    }
    if (g_init_sem != NULL) {
        sem_close(g_init_sem);
        sem_unlink(INIT_SEM_NAME);
        g_init_sem = NULL;
    }
}

/**
 * @brief Obtém o ponteiro para o semáforo step.
 * 
 * @return Ponteiro para o semáforo step.
 */
sem_t* get_step_semaphore(void) { return g_step_sem; }

/**
 * @brief Obtém o ponteiro para o semáforo done.
 * 
 * @return Ponteiro para o semáforo done.
 */
sem_t* get_done_semaphore(void) { return g_done_sem; }

/**
 * @brief Obtém o ponteiro para o semáforo init.
 * 
 * @return Ponteiro para o semáforo init.
 */
sem_t* get_init_semaphore(void) { return g_init_sem; }
