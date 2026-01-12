CC = gcc
CFLAGS = -Wall -Wextra -fanalyzer -std=c11 -g -I$(SRCDIR) # Add SRCDIR to include path for headers
LDFLAGS = -lm

# Directories
SRCDIR = src
OBJDIR = obj
BINDIR = bin

# Source files (path relative to root)
SOURCES = $(wildcard $(SRCDIR)/*.c)

# Object files (path relative to root, placed in OBJDIR)
# $(notdir ...) extracts the filename from the path
# $(patsubst ...) replaces .c with .o
OBJECTS = $(patsubst $(SRCDIR)/%.c,$(OBJDIR)/%.o,$(SOURCES))

# Executable name (path relative to root, placed in BINDIR)
TARGET = $(BINDIR)/drone_simulation

# Headers (for dependency tracking, path relative to root)
HEADERS = $(wildcard $(SRCDIR)/*.h)

all: $(TARGET)

# Rule to link the executable
# Create BINDIR if it doesn't exist before trying to place the target there
$(TARGET): $(OBJECTS) | $(BINDIR)
	$(CC) $(CFLAGS) $(OBJECTS) -o $(TARGET) $(LDFLAGS)

# Pattern rule to compile C source files from SRCDIR into object files in OBJDIR
# Create OBJDIR if it doesn't exist before trying to place object files there
$(OBJDIR)/%.o: $(SRCDIR)/%.c $(HEADERS) | $(OBJDIR)
	$(CC) $(CFLAGS) -c $< -o $@

# Rules to create directories if they don't exist
# These are order-only prerequisites (indicated by | )
# They run if the directory doesn't exist but don't cause a rebuild if only the directory timestamp changes.
$(BINDIR):
	mkdir -p $(BINDIR)

$(OBJDIR):
	mkdir -p $(OBJDIR)

clean:
	rm -rf $(OBJDIR) $(BINDIR) $(REPORT_FILENAME) # Use rm -rf to remove directories

run: $(TARGET)
	./$(TARGET) figure.fig # figure.fig and scripts/ are assumed to be at the root or specified path

.PHONY: all clean run