#ifndef SIM_SIGNALS_H
#define SIM_SIGNALS_H

#include <signal.h>
#include <sys/types.h> 

int init_signal_handlers(void);
void cleanup_signal_handlers(void);

#endif 