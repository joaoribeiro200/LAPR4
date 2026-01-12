# Compiler and flags
CC = gcc
CFLAGS = -Wall -Wextra -fanalyzer -pthread -Iinclude -g 

LDFLAGS = -lrt -lm

# Source and build directories
SRC_DIR = src
BUILD_DIR = build

# Source files
SRCS = $(SRC_DIR)/controller.c \
       $(SRC_DIR)/drone.c \
       $(SRC_DIR)/sim_shared.c \
       $(SRC_DIR)/sim_sync.c \
       $(SRC_DIR)/sim_signals.c \
       $(SRC_DIR)/sim_log.c \
       $(SRC_DIR)/collision_detector.c \
       $(SRC_DIR)/report_generator.c \
       $(SRC_DIR)/step_manager.c

# Object files
OBJS = $(patsubst $(SRC_DIR)/%.c, $(BUILD_DIR)/%.o, $(SRCS))

# Output binary name
TARGET = $(BUILD_DIR)/simulator

# Default rule
all: $(TARGET)

# Link the final executable
$(TARGET): $(OBJS)
	$(CC) $(CFLAGS) $^ -o $@ $(LDFLAGS)

# Compile each .c to .o
$(BUILD_DIR)/%.o: $(SRC_DIR)/%.c | $(BUILD_DIR)
	$(CC) $(CFLAGS) -c $< -o $@ $(LDFLAGS)

# Ensure build directory exists
$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

# Clean compiled files
clean:
	rm -rf $(BUILD_DIR)

.PHONY: all clean
