#include <stdio.h>
#include <stdlib.h>
#include <stdarg.h>
#include <time.h>
#include <string.h>
#include "sim_log.h"

/**
 * @brief Nível mínimo global de logs.
 *
 * Logs com nível inferior a este não são exibidos.
 * Valor padrão: LOG_DEBUG.
 */
log_level_t g_min_log_level = LOG_DEBUG;

/**
 * @brief Define o nível mínimo de log global.
 *
 * @param level Nível mínimo de log (LOG_DEBUG, LOG_INFO, etc).
 */
void set_log_level(log_level_t level) {
    g_min_log_level = level;
}

/**
 * @brief Obtém o timestamp atual no formato "YYYY-MM-DD HH:MM:SS".
 *
 * @param buffer Buffer onde será armazenado o timestamp.
 * @param size Tamanho do buffer.
 */
static void get_timestamp(char* buffer, size_t size) {
    time_t now = time(NULL);
    struct tm* tm_info = localtime(&now);
    strftime(buffer, size, "%Y-%m-%d %H:%M:%S", tm_info);
}

/**
 * @brief Converte um nível de log para sua string representativa.
 *
 * @param level Nível de log.
 * @return String textual do nível de log.
 */
static const char* get_level_string(log_level_t level) {
    switch (level) {
        case LOG_DEBUG: return "DEBUG";
        case LOG_INFO:  return "INFO";
        case LOG_WARN:  return "WARN";
        case LOG_ERROR: return "ERROR";
        default:        return "UNKNOWN";
    }
}

/**
 * @brief Retorna o código ANSI da cor para o nível de log informado.
 *
 * @param level Nível de log.
 * @return Código ANSI para a cor correspondente.
 */
static const char* get_level_color(log_level_t level) {
    switch (level) {
        case LOG_DEBUG: return "\033[36m"; // Ciano
        case LOG_INFO:  return "\033[32m"; // Verde
        case LOG_WARN:  return "\033[33m"; // Amarelo
        case LOG_ERROR: return "\033[31m"; // Vermelho
        default:        return "\033[0m";  // Reset
    }
}

/**
 * @brief Registra uma mensagem de log no stdout com formatação e cor.
 *
 * Se o nível do log for inferior ao nível mínimo configurado,
 * a mensagem será ignorada.
 *
 * @param level Nível do log (DEBUG, INFO, WARN, ERROR).
 * @param component Nome do componente que gera o log.
 * @param format String de formato printf.
 * @param ... Argumentos variáveis para a string de formato.
 */
void sim_log(log_level_t level, const char* component, const char* format, ...) {

    if (level < g_min_log_level) {
        return;
    }

    char timestamp[20];
    get_timestamp(timestamp, sizeof(timestamp));
    
    const char* color = get_level_color(level);
    const char* level_str = get_level_string(level);
    
    printf("%s[%s] [%s] [%s] ", color, timestamp, level_str, component);
    
    va_list args;
    va_start(args, format);
    vprintf(format, args);
    va_end(args);
    
    printf("\033[0m\n");
    fflush(stdout);
}
