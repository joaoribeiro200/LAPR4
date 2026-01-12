#include "drone_parser.h"
#include <stdio.h>  // For FILE, fopen, fclose, fgets, sscanf, perror, fprintf
#include <string.h> // For strcmp (if needed, not directly here)

int parse_drone_script(const char *script_filename,
                       DroneMovement movements[],
                       int max_movements) {
    FILE *file = fopen(script_filename, "r");
    if (!file) {
        perror("DroneParser: Error opening script file");
        return 0;
    }

    int count = 0;
    char line[256];
    while (fgets(line, sizeof(line), file) && count < max_movements) {
        // Skip comments and empty lines
        if (line[0] == '#' || line[0] == '\n' || line[0] == '\r') {
            continue;
        }
        // Try to parse the line for timestamp and 3D coordinates
        if (sscanf(line, "%lf;%lf;%lf;%lf",
                   &movements[count].timestamp,
                   &movements[count].pos.x,
                   &movements[count].pos.y,
                   &movements[count].pos.z) == 4) {
            count++;
        } else {
            // Print an error if a line doesn't match the expected format (and isn't a comment/empty)
            fprintf(stderr, "DroneParser: Error parsing line in script '%s': %s", script_filename, line);
        }
    }
    fclose(file);
    return count;
}