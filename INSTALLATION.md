# Installation Guide - Shuttle Management System

Complete installation instructions for Windows, macOS, and Linux.

## Table of Contents
1. [Prerequisites Installation](#prerequisites-installation)
2. [Application Setup](#application-setup)
3. [Platform-Specific Instructions](#platform-specific-instructions)
4. [Verification](#verification)
5. [Troubleshooting](#troubleshooting)

---

## Prerequisites Installation

### 1. Install Java Development Kit (JDK) 11 or Later

#### Windows
1. Download OpenJDK from [Adoptium](https://adoptium.net/)
2. Choose version 11 (LTS) or later
3. Run the installer (.msi or .exe)
4. During installation, check "Add to PATH" option
5. Click through the installation wizard

**Verify installation:**
```cmd
java -version
javac -version
```

#### macOS
```bash
# Using Homebrew (recommended)
brew install openjdk@11

# Set JAVA_HOME
echo 'export JAVA_HOME=$(/usr/libexec/java_home -v11)' >> ~/.zshrc
source ~/.zshrc

# Or download from Adoptium and install the .pkg file
```

**Verify installation:**
```bash
java -version
javac -version
```

#### Linux (Ubuntu/Debian)
```bash
# Install OpenJDK 11
sudo apt update
sudo apt install openjdk-11-jdk

# Set JAVA_HOME
echo 'export JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64' >> ~/.bashrc
source ~/.bashrc
```

**Verify installation:**
```bash
java -version
javac -version
```

#### Linux (Fedora/RHEL/CentOS)
```bash
# Install OpenJDK 11
sudo dnf install java-11-openjdk-devel

# Set JAVA_HOME
echo 'export JAVA_HOME=/usr/lib/jvm/java-11-openjdk' >> ~/.bashrc
source ~/.bashrc
```

### 2. Install Apache Maven

#### Windows
1. Download Maven from [Maven Download Page](https://maven.apache.org/download.cgi)
2. Extract to `C:\Program Files\Apache\maven`
3. Add to PATH:
   - Open System Properties → Environment Variables
   - Add `C:\Program Files\Apache\maven\bin` to PATH
   - Create `MAVEN_HOME` variable: `C:\Program Files\Apache\maven`

**Verify installation:**
```cmd
mvn -version
```

#### macOS
```bash
# Using Homebrew (recommended)
brew install maven

# Or download binary and extract
# curl -O https://dlcdn.apache.org/maven/maven-3/3.9.5/binaries/apache-maven-3.9.5-bin.tar.gz
# tar xzvf apache-maven-3.9.5-bin.tar.gz
# sudo mv apache-maven-3.9.5 /opt/maven
# echo 'export PATH=/opt/maven/bin:$PATH' >> ~/.zshrc
```

**Verify installation:**
```bash
mvn -version
```

#### Linux (Ubuntu/Debian)
```bash
sudo apt update
sudo apt install maven
```

**Verify installation:**
```bash
mvn -version
```

#### Linux (Fedora/RHEL/CentOS)
```bash
sudo dnf install maven
```

---

## Application Setup

### Step 1: Extract Project Files

Extract the project archive to your preferred location:

**Windows:**
```
C:\Users\YourUsername\Documents\shuttle-management\
```

**macOS/Linux:**
```
~/Documents/shuttle-management/
```

### Step 2: Navigate to Project Directory

**Windows:**
```cmd
cd C:\Users\YourUsername\Documents\shuttle-management
```

**macOS/Linux:**
```bash
cd ~/Documents/shuttle-management
```

### Step 3: Build the Application

#### Using Build Scripts (Recommended)

**Windows:**
```cmd
build.bat
```

**macOS/Linux:**
```bash
chmod +x build.sh run.sh
./build.sh
```

#### Using Maven Commands

All platforms:
```bash
mvn clean package
```

**Expected output:**
```
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

### Step 4: Verify Build

Check that the JAR file was created:

**Windows:**
```cmd
dir target\shuttle-management-1.0.0.jar
```

**macOS/Linux:**
```bash
ls -lh target/shuttle-management-1.0.0.jar
```

You should see a file approximately 15-20 MB in size.

---

## Platform-Specific Instructions

### Windows Installation

1. **Extract project files**
   ```cmd
   # Right-click ZIP file → Extract All
   # Or use command line:
   tar -xf shuttle-management.zip
   ```

2. **Open Command Prompt**
   - Press `Win + R`
   - Type `cmd` and press Enter
   - Navigate to project folder

3. **Build**
   ```cmd
   cd path\to\shuttle-management
   build.bat
   ```

4. **Run**
   ```cmd
   run.bat
   ```

5. **Create Desktop Shortcut (Optional)**
   - Right-click `run.bat` → Send to → Desktop (create shortcut)
   - Or create a shortcut to:
     ```
     java -jar "C:\full\path\to\target\shuttle-management-1.0.0.jar"
     ```

### macOS Installation

1. **Extract project files**
   ```bash
   unzip shuttle-management.zip
   # Or double-click in Finder
   ```

2. **Open Terminal**
   - Press `Cmd + Space`
   - Type "Terminal" and press Enter

3. **Make scripts executable**
   ```bash
   cd ~/Documents/shuttle-management
   chmod +x build.sh run.sh
   ```

4. **Build**
   ```bash
   ./build.sh
   ```

5. **Run**
   ```bash
   ./run.sh
   ```

6. **Create Application Launcher (Optional)**
   Create a file `ShuttleManagement.command` with:
   ```bash
   #!/bin/bash
   cd ~/Documents/shuttle-management
   java -jar target/shuttle-management-1.0.0.jar
   ```
   Make it executable:
   ```bash
   chmod +x ShuttleManagement.command
   ```
   Double-click to run.

### Linux Installation

1. **Extract project files**
   ```bash
   unzip shuttle-management.zip
   # Or: tar -xzf shuttle-management.tar.gz
   ```

2. **Open Terminal**
   - Press `Ctrl + Alt + T`

3. **Make scripts executable**
   ```bash
   cd ~/shuttle-management
   chmod +x build.sh run.sh
   ```

4. **Build**
   ```bash
   ./build.sh
   ```

5. **Run**
   ```bash
   ./run.sh
   ```

6. **Create Desktop Entry (Optional)**
   Create `~/.local/share/applications/shuttle-management.desktop`:
   ```ini
   [Desktop Entry]
   Name=Shuttle Management
   Comment=Shuttle/Taxi Management System
   Exec=java -jar /home/username/shuttle-management/target/shuttle-management-1.0.0.jar
   Icon=applications-java
   Terminal=false
   Type=Application
   Categories=Office;
   ```

---

## Verification

### Test Run

After building, run the application:

1. **Expected behavior:**
   - Login window appears within 5 seconds
   - Window is properly sized and centered
   - "Shuttle Management System" title visible

2. **Login test:**
   - Username: `admin`
   - Password: `admin123`
   - Click "Login" or press Enter

3. **Success indicators:**
   - Main application window opens
   - Five tabs visible (Bookings, Map & Tracking, Vehicles & Drivers, Dashboard, Reports)
   - Status bar shows: "Logged in as: System Administrator (Manager)"

### Feature Quick Test

1. **Bookings Tab**
   - You should see 5 sample bookings
   - Try filtering by status

2. **Map Tab**
   - Five vehicles should be visible on the grid
   - Try clicking "Start Simulation"
   - Vehicles should move smoothly

3. **Vehicles & Drivers Tab**
   - Top section shows 5 vehicles
   - Bottom section shows 5 drivers

4. **Dashboard Tab**
   - KPI cards show statistics
   - Two charts visible

5. **Reports Tab**
   - Select date range
   - Click "Load Report"
   - Data should populate

---

## Troubleshooting

### Issue: "Java command not found"

**Solution:**
```bash
# Check if Java is installed
which java  # macOS/Linux
where java  # Windows

# If not found, Java is not in PATH
# Reinstall Java and ensure "Add to PATH" is checked
```

### Issue: "Maven command not found"

**Solution:**
```bash
# Check if Maven is installed
which mvn  # macOS/Linux
where mvn  # Windows

# If not found, Maven is not in PATH
# Reinstall Maven or add to PATH manually
```

### Issue: "Permission denied" (Linux/macOS)

**Solution:**
```bash
chmod +x build.sh run.sh
```

### Issue: "UnsupportedClassVersionError"

**Cause:** Java version too old

**Solution:**
```bash
# Check current Java version
java -version

# Must be 11 or higher
# Install newer Java and set JAVA_HOME
```

### Issue: Build fails with dependency errors

**Solution:**
```bash
# Clear Maven cache
rm -rf ~/.m2/repository  # macOS/Linux
rmdir /s %USERPROFILE%\.m2\repository  # Windows

# Rebuild
mvn clean package
```

### Issue: "Address already in use" or database locked

**Solution:**
```bash
# Another instance is running
# Find and kill the process (macOS/Linux):
ps aux | grep shuttle-management
kill [PID]

# Windows:
tasklist | findstr java
taskkill /PID [PID] /F

# Or delete database file:
rm shuttle.db  # Will recreate on next run
```

### Issue: GUI appears but is blank/frozen

**Solution:**
1. Check console for error messages
2. Try running with: `java -Dsun.java2d.opengl=false -jar target/shuttle-management-1.0.0.jar`
3. Update graphics drivers

### Issue: Can't generate PDF invoices

**Solution:**
1. Check write permissions in application directory
2. Ensure iText dependencies are included:
   ```bash
   mvn dependency:tree | grep itext
   ```
3. Try running from a directory where you have write access

### Issue: Charts not displaying

**Solution:**
1. Check JFreeChart dependency:
   ```bash
   mvn dependency:tree | grep jfree
   ```
2. Ensure Java Swing/AWT is properly configured
3. Try: `java -Djava.awt.headless=false -jar target/shuttle-management-1.0.0.jar`

---

## System Requirements

### Minimum Requirements
- **OS**: Windows 10, macOS 10.14, Linux (any modern distro)
- **CPU**: 1 GHz dual-core processor
- **RAM**: 2 GB
- **Disk Space**: 100 MB for application + 50 MB for database
- **Display**: 1024×768 resolution

### Recommended Requirements
- **OS**: Windows 11, macOS 12+, Linux (Ubuntu 20.04+)
- **CPU**: 2 GHz quad-core processor
- **RAM**: 4 GB or more
- **Disk Space**: 500 MB free space
- **Display**: 1920×1080 resolution or higher

---

## Post-Installation

### Optional Configuration

1. **Change default port (if needed)**
   - Not applicable for this desktop application

2. **Database location**
   - By default: `shuttle.db` in working directory
   - To change: Modify `DatabaseManager.java` DB_URL

3. **Increase Java heap size (for large datasets)**
   ```bash
   java -Xmx1024m -jar target/shuttle-management-1.0.0.jar
   ```

### Updates and Maintenance

**To update the application:**
1. Extract new version to same directory
2. Run `build.sh` or `build.bat` again
3. Database file (`shuttle.db`) will be preserved

**To reset the application:**
```bash
# Delete database file
rm shuttle.db  # macOS/Linux
del shuttle.db  # Windows

# Application will recreate with sample data on next run
```

---

## Support

If you encounter issues not covered here:

1. Check console output for error messages
2. Review `README.md` for detailed documentation
3. Ensure all prerequisites are correctly installed
4. Try a clean rebuild: `mvn clean package`

---

**Installation complete! You're ready to use the Shuttle Management System.**

Proceed to `QUICKSTART.md` for usage instructions.