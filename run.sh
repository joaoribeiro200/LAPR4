#!/bin/bash

JAR_NAME="shodrone.app1-0.1.0.jar"
DEPLOY_DIR="deploy"
MAIN_CLASS="hello.HelloWorld"

cd "$DEPLOY_DIR" || exit 1

echo "Running Java application..."

# Use dependencies in classpath (semicolon for Windows, colon for Unix)
java -cp "$JAR_NAME:dependency/*" "$MAIN_CLASS" &

echo "Application started."
