#ifndef FIGURE_PARSER_H
#define FIGURE_PARSER_H

#include "common.h"

// Function to parse the figure file.
// Populates num_drones_ptr and drone_scripts array.
// Returns 0 on success, -1 on failure.
int parse_figure_file(const char *filename,
                      int *num_drones_ptr,
                      char drone_scripts[MAX_DRONES][MAX_FILENAME_LEN]);

#endif