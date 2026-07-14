#!/bin/bash
# Hospital Management System - Build & Run Script
# Requirements: Java JDK 17+ (javac + java)

echo "================================================"
echo "  Hospital Management System - Build Script"
echo "================================================"

# Check javac
if ! command -v javac &> /dev/null; then
    echo "ERROR: 'javac' not found. Please install JDK 17+."
    echo "  Ubuntu/Debian: sudo apt install default-jdk"
    echo "  Fedora:        sudo dnf install java-17-openjdk-devel"
    echo "  macOS:         brew install openjdk@17"
    echo "  Windows:       Download from https://adoptium.net"
    exit 1
fi

echo "[1/3] Cleaning previous build..."
rm -rf out
mkdir -p out

echo "[2/3] Compiling sources..."
find src -name "*.java" > sources.txt
javac -d out @sources.txt

if [ $? -ne 0 ]; then
    echo "COMPILATION FAILED. Check errors above."
    exit 1
fi

echo "[3/3] Build successful! Launching HMS..."
echo ""
echo "Default Login Credentials:"
echo "  Admin:   admin    / admin123"
echo "  Doctor:  drsmith  / doc123"
echo "  Doctor:  drpatel  / doc456"
echo "  Patient: patient1 / pat123"
echo ""
echo "  (New patients can register via 'Register Here' button)"
echo ""

java -cp out com.hms.Main
