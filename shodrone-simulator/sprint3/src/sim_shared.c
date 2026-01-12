#include <stdio.h>
#include <stdlib.h>
#include <fcntl.h>
#include <sys/mman.h>
#include <unistd.h>
#include <string.h>
#include <pthread.h>
#include <errno.h>
#include "sim_shared.h"
#include "sim_log.h"

static shared_memory_t *g_shm = NULL;
static int g_shm_fd = -1;

/**
 * @brief Inicializa a memória partilhada para a simulação.
 * 
 * Cria e configura a memória partilhada, inicializa
 * mutexes e variáveis de condição para sincronização.
 * 
 * @param num_drones Número total de drones na simulação.
 * @param total_steps Número total de passos da simulação.
 * @return 0 em sucesso, -1 em erro.
 */
int init_shared_memory(int num_drones, int total_steps)
{
    LOG_INFO("SHM", "Initializing shared memory for %d drones, %d steps", num_drones, total_steps);

    g_shm_fd = shm_open(SHM_NAME, O_CREAT | O_RDWR, 0666);
    if (g_shm_fd == -1)
    {
        LOG_ERROR("SHM", "Failed to create shared memory: %s", strerror(errno));
        return -1;
    }
    LOG_DEBUG("SHM", "Shared memory created successfully");

    if (ftruncate(g_shm_fd, sizeof(shared_memory_t)) == -1)
    {
        LOG_ERROR("SHM", "Failed to set shared memory size: %s", strerror(errno));
        close(g_shm_fd);
        shm_unlink(SHM_NAME);
        return -1;
    }
    LOG_DEBUG("SHM", "Shared memory size set to %zu bytes", sizeof(shared_memory_t));

    g_shm = mmap(NULL, sizeof(shared_memory_t), PROT_READ | PROT_WRITE, MAP_SHARED, g_shm_fd, 0);
    if (g_shm == MAP_FAILED) {
        LOG_ERROR("SHM", "Failed to map shared memory: %s", strerror(errno));
        close(g_shm_fd);
        shm_unlink(SHM_NAME);
        return -1;
    }

    g_shm->meta.num_drones = num_drones;
    g_shm->meta.total_steps = total_steps;
    g_shm->meta.current_step = 0;
    g_shm->meta.simulation_done = 0;
    g_shm->meta.total_collisions_detected = 0;

    memset(g_shm->drones, 0, sizeof(drone_state_t) * MAX_DRONES);
    
    pthread_mutexattr_t m_attr;
    pthread_mutexattr_init(&m_attr);
    pthread_mutexattr_setpshared(&m_attr, PTHREAD_PROCESS_SHARED);
    if (pthread_mutex_init(&g_shm->shm_mutex, &m_attr) != 0 ||
        pthread_mutex_init(&g_shm->collision_mutex, &m_attr) != 0 ||
        pthread_mutex_init(&g_shm->report_mutex, &m_attr) != 0)
    {
        LOG_ERROR("SHM", "Failed to initialize mutexes: %s", strerror(errno));
        return -1;
    }
    pthread_mutexattr_destroy(&m_attr);

    pthread_condattr_t c_attr;
    pthread_condattr_init(&c_attr);
    pthread_condattr_setpshared(&c_attr, PTHREAD_PROCESS_SHARED);

    if (pthread_cond_init(&g_shm->collision_cond, &c_attr) != 0 ||
        pthread_cond_init(&g_shm->report_cond, &c_attr) != 0)
    {
        LOG_ERROR("SHM", "Failed to initialize condition variables: %s", strerror(errno));
        return -1;
    }
    pthread_condattr_destroy(&c_attr);

    return 0;
}

/**
 * @brief Liberta os recursos da memória partilhada.
 * 
 * Destrói mutexes e variáveis de condição, desmapeia
 * a memória partilhada e remove o objeto de memória partilhada.
 */
void cleanup_shared_memory(void)
{
    LOG_INFO("SHM", "Cleaning up shared memory");
    if (g_shm != NULL)
    {
        pthread_mutex_destroy(&g_shm->shm_mutex);
        pthread_mutex_destroy(&g_shm->collision_mutex);
        pthread_mutex_destroy(&g_shm->report_mutex);
        pthread_cond_destroy(&g_shm->collision_cond);
        pthread_cond_destroy(&g_shm->report_cond);
        munmap(g_shm, sizeof(shared_memory_t));
        g_shm = NULL;
        LOG_DEBUG("SHM", "Shared memory unmapped");
    }
    if (g_shm_fd != -1)
    {
        close(g_shm_fd);
        shm_unlink(SHM_NAME);
        g_shm_fd = -1;
        LOG_DEBUG("SHM", "Shared memory file descriptor closed and unlinked");
    }
}

/**
 * @brief Obtém o ponteiro para a memória partilhada.
 * 
 * @return Ponteiro para a estrutura da memória partilhada.
 */
shared_memory_t *get_shared_memory(void)
{
    return g_shm;
}
