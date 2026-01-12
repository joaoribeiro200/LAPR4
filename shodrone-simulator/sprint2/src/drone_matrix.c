#include "drone_matrix.h"
#include <string.h>
#include <math.h>

void drone_matrix_init(DroneMatrix* matrix) {
    memset(matrix, 0, sizeof(DroneMatrix));
}

static int timestamp_exists(double* arr, int count, double ts) {
    for (int i = 0; i < count; ++i)
        if (fabs(arr[i] - ts) < 1e-6) return 1;
    return 0;
}

static void sort_timestamps(double* arr, int count) {
    for (int i = 0; i < count-1; ++i)
        for (int j = i+1; j < count; ++j)
            if (arr[i] > arr[j]) {
                double tmp = arr[i];
                arr[i] = arr[j];
                arr[j] = tmp;
            }
}

void drone_matrix_build(DroneMatrix* matrix, DroneDataMessage* updates, int num_updates) {
    // Collect unique timestamps
    matrix->tindex.count = 0;
    for (int i = 0; i < num_updates; ++i) {
        double ts = updates[i].timestamp;
        if (!timestamp_exists(matrix->tindex.timestamps, matrix->tindex.count, ts)) {
            matrix->tindex.timestamps[matrix->tindex.count++] = ts;
        }
    }
    sort_timestamps(matrix->tindex.timestamps, matrix->tindex.count);

    // Clear valid flags
    memset(matrix->valid, 0, sizeof(matrix->valid));

    // Fill positions
    for (int i = 0; i < num_updates; ++i) {
        double ts = updates[i].timestamp;
        int drone_id = updates[i].drone_id;
        int t_idx = drone_matrix_find_time_idx(matrix, ts);
        if (t_idx >= 0 && drone_id >= 0 && drone_id < MAX_DRONES) {
            matrix->positions[t_idx][drone_id] = updates[i].pos;
            matrix->valid[t_idx][drone_id] = true;
        }
    }
}

int drone_matrix_find_time_idx(const DroneMatrix* matrix, double timestamp) {
    for (int i = 0; i < matrix->tindex.count; ++i)
        if (fabs(matrix->tindex.timestamps[i] - timestamp) < 1e-6)
            return i;
    return -1;
}