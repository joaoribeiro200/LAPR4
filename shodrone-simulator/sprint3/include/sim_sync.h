#ifndef SIM_SYNC_H
#define SIM_SYNC_H

#include <semaphore.h>

#define STEP_SEM_NAME "/step_sem"
#define DONE_SEM_NAME "/done_sem"
#define INIT_SEM_NAME "/init_sem"

int init_semaphores(void);
void cleanup_semaphores(void);
sem_t* get_step_semaphore(void);
sem_t* get_done_semaphore(void);
sem_t* get_init_semaphore(void); 

#endif // SIM_SYNC_H