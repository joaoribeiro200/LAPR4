#include <stdio.h>
#include <stdlib.h>
#include <signal.h>
#include <unistd.h>
#include <errno.h>
#include "sim_signals.h"
#include "sim_shared.h"
#include "sim_sync.h"
#include "sim_log.h"

/**
 * @brief Handler para sinais que executa a limpeza e termina o programa.
 * 
 * @param signo Número do sinal recebido.
 * @param info Informação adicional do sinal (não usada).
 * @param context Contexto do sinal (não usado).
 */
static void cleanup_handler(int signo, siginfo_t *info, void *context) {
    (void)info;
    (void)context;

    LOG_INFO("SIGNAL", "Received signal %d, cleaning up", signo);

    cleanup_shared_memory();
    cleanup_semaphores();

    LOG_INFO("SIGNAL", "Cleanup complete, exiting");
    exit(signo);
}

/**
 * @brief Inicializa os handlers de sinal para SIGINT e SIGTERM.
 * 
 * @return 0 em sucesso, -1 em caso de falha.
 */
int init_signal_handlers(void) {
    LOG_INFO("SIGNAL", "Initializing signal handlers");

    struct sigaction sa;
    sa.sa_sigaction = cleanup_handler;
    sa.sa_flags = SA_SIGINFO;
    sigemptyset(&sa.sa_mask);

    if (sigaction(SIGINT, &sa, NULL) == -1 ||
        sigaction(SIGTERM, &sa, NULL) == -1) {
        LOG_ERROR("SIGNAL", "Failed to set up signal handlers: %s", strerror(errno));
        return -1;
    }

    LOG_DEBUG("SIGNAL", "Signal handlers initialized successfully");
    return 0;
}

/**
 * @brief Função de limpeza para handlers de sinal.
 * 
 * No momento não executa nenhuma ação, pois os handlers são removidos
 * automaticamente quando o processo termina.
 */
void cleanup_signal_handlers(void) {
}
