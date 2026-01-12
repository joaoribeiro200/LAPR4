#ifndef DRONE_PARSER_H
#define DRONE_PARSER_H

#include "common.h" // For DroneMovement, MAX_SCRIPT_LINES

// Parses the drone's movement script file.
// Fills the movements array and returns the number of movements parsed.
// Returns 0 if the file cannot be opened or no movements are found.
int parse_drone_script(const char *script_filename,
                       DroneMovement movements[],
                       int max_movements);

#endif