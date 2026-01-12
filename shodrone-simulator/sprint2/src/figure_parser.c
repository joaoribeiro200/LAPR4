#include "figure_parser.h"

int parse_figure_file(const char *filename,
                      int *num_drones_ptr,
                      char drone_scripts_arr[MAX_DRONES][MAX_FILENAME_LEN]) {
    FILE *file = fopen(filename, "r");
    if (!file) {
        perror("FigureParser: Error opening figure file");
        return -1;
    }

    char line[256];
    char key[100];
    char value[MAX_FILENAME_LEN];

    // Read NUM_DRONES
    if (fgets(line, sizeof(line), file)) {
        if (sscanf(line, "%[^:]: %d", key, num_drones_ptr) == 2) {
            if (strcmp(key, "NUM_DRONES") != 0 || *num_drones_ptr <= 0 || *num_drones_ptr > MAX_DRONES) {
                fprintf(stderr, "FigureParser: Invalid NUM_DRONES format or value.\n");
                fclose(file);
                return -1;
            }
        } else {
            fprintf(stderr, "FigureParser: Could not parse NUM_DRONES.\n");
            fclose(file);
            return -1;
        }
    } else {
        fprintf(stderr, "FigureParser: Figure file empty or read error.\n");
        fclose(file);
        return -1;
    }

    // Read DRONE_i_SCRIPT
    for (int i = 0; i < *num_drones_ptr; ++i) {
        if (fgets(line, sizeof(line), file)) {
            char expected_key[100];
            snprintf(expected_key, sizeof(expected_key), "DRONE_%d_SCRIPT", i);
            if (sscanf(line, "%[^:]: %s", key, value) == 2) {
                if (strcmp(key, expected_key) == 0) {
                    strncpy(drone_scripts_arr[i], value, MAX_FILENAME_LEN - 1);
                    drone_scripts_arr[i][MAX_FILENAME_LEN - 1] = '\0';
                } else {
                    fprintf(stderr, "FigureParser: Expected key %s, got %s.\n", expected_key, key);
                    fclose(file);
                    return -1;
                }
            } else {
                fprintf(stderr, "FigureParser: Could not parse drone script line for drone %d.\n", i);
                fclose(file);
                return -1;
            }
        } else {
            fprintf(stderr, "FigureParser: Not enough drone script entries in figure file.\n");
            fclose(file);
            return -1;
        }
    }

    fclose(file);
    return 0;
}