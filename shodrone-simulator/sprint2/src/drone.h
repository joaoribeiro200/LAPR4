#ifndef DRONE_H
#define DRONE_H

// Main function for the drone process.
// This is called by main.c after forking.
// drone_id: The logical ID of this drone.
// script_filename: Path to the drone's movement script.
// pipe_write_fd: File descriptor for the write end of the pipe to the main process.
void drone_main(int drone_id, const char* script_filename, int pipe_write_fd);

#endif