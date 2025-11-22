#!/bin/bash
# run.sh - Run script for Shuttle Management System

echo "==========================================="
echo "Shuttle Management System"
echo "==========================================="
echo ""

# Check if JAR exists
if [ ! -f "target/shuttle-management-1.0.0.jar" ]; then
    echo "ERROR: Application JAR not found!"
    echo "Please build the application first:"
    echo "  ./build.sh"
    echo ""
    exit 1
fi

echo "Starting Shuttle Management System..."
echo ""
echo "Default credentials:"
echo "  Username: admin"
echo "  Password: admin123"
echo ""
echo "Press Ctrl+C to stop the application"
echo "==========================================="
echo ""

# Run the application
java -jar target/shuttle-management-1.0.0.jar