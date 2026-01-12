#!/bin/bash

JAR_NAME="shodrone.app1-0.1.0.jar"
SOURCE_DIR="shodrone.app1/target"
DEPLOY_DIR="deploy"

echo "Deploying Java application..."

# Create deploy directory if it doesn't exist
mkdir -p "$DEPLOY_DIR"

# Copy the main JAR
cp "$SOURCE_DIR/$JAR_NAME" "$DEPLOY_DIR"

# Optional: copy dependencies if they exist
if [ -d "$SOURCE_DIR/dependency" ]; then
    cp -r "$SOURCE_DIR/dependency" "$DEPLOY_DIR/"
fi

echo "Deployment complete."
