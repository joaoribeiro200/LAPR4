#!/usr/bin/env bash

# Check if JAVA_HOME is defined
if [ -z "$JAVA_HOME" ]; then
  echo "Error: JAVA_HOME environment variable isn't defined."
  exit 1
fi

# Check if mvn command is available
if ! command -v mvn &> /dev/null; then
  echo "Error: mvn command not found."
  exit 1
fi

# Execute Maven commands with desired lifecycle phase (e.g., package, clean, test, etc.)
mvn $1 dependency:copy-dependencies package

# Handle potential Maven errors
if [ $? -ne 0 ]; then
  echo "Error: Maven build failed."
  exit 1
fi

echo "Maven build completed successfully!"