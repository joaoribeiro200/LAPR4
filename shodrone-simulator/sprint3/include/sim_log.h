#ifndef SIM_LOG_H
#define SIM_LOG_H

#include <stdio.h>
#include <time.h>
#include <string.h>

typedef enum {
    LOG_DEBUG = 0,
    LOG_INFO,
    LOG_WARN,
    LOG_ERROR
} log_level_t;

extern log_level_t g_min_log_level;

void set_log_level(log_level_t level);

void sim_log(log_level_t level, const char* component, const char* format, ...);

#define LOG_DEBUG(component, ...) sim_log(LOG_DEBUG, component, __VA_ARGS__) 
#define LOG_INFO(component, ...)  sim_log(LOG_INFO, component, __VA_ARGS__)
#define LOG_WARN(component, ...)  sim_log(LOG_WARN, component, __VA_ARGS__)
#define LOG_ERROR(component, ...) sim_log(LOG_ERROR, component, __VA_ARGS__)

#endif 