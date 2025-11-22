#!/bin/bash
# build.sh - Build script for Shuttle Management System

echo "==========================================="
echo "Shuttle Management System - Build Script"
echo "==========================================="
echo ""

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "ERROR: Java is not installed or not in PATH"
    echo "Please install Java 11 or later"
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | awk -F '.' '{print $1}')
if [ "$JAVA_VERSION" -lt 11 ]; then
    echo "ERROR: Java 11 or later is required"
    echo "Current version: $(java -version 2>&1 | head -n 1)"
    exit 1
fi

echo "✓ Java version check passed"

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven is not installed or not in PATH"
    echo "Please install Maven 3.6 or later"
    exit 1
fi

echo "✓ Maven check passed"
echo ""

# Clean previous builds
echo "Cleaning previous builds..."
mvn clean

# Compile and package
echo ""
echo "Building application..."
mvn package -DskipTests

# Check if build was successful
if [ $? -eq 0 ]; then
    echo ""
    echo "==========================================="
    echo "✓ BUILD SUCCESSFUL!"
    echo "==========================================="
    echo ""
    echo "Executable JAR created at:"
    echo "  target/shuttle-management-1.0.0.jar"
    echo ""
    echo "To run the application:"
    echo "  java -jar target/shuttle-management-1.0.0.jar"
    echo ""
    echo "Or execute:"
    echo "  ./run.sh"
    echo ""
else
    echo ""
    echo "==========================================="
    echo "✗ BUILD FAILED!"
    echo "==========================================="
    echo ""
    echo "Please check the error messages above"
    exit 1
fi