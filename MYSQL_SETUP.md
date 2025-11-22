# MySQL Setup Guide for Shuttle Management System

This guide will help you set up MySQL database for the Shuttle Management System.

## Table of Contents
1. [Installing MySQL](#installing-mysql)
2. [Creating the Database](#creating-the-database)
3. [Configuring the Application](#configuring-the-application)
4. [Verification](#verification)
5. [Troubleshooting](#troubleshooting)

---

## Installing MySQL

### Windows

1. **Download MySQL Installer**
   - Visit: https://dev.mysql.com/downloads/installer/
   - Download MySQL Installer for Windows
   - Choose "mysql-installer-community" (larger file, includes all components)

2. **Run the Installer**
   - Double-click the downloaded `.msi` file
   - Choose "Custom" installation type
   - Select these components:
     - MySQL Server 8.0.x
     - MySQL Workbench (optional, but recommended)
     - MySQL Shell (optional)

3. **Configure MySQL Server**
   - **Type and Networking:**
     - Config Type: Development Computer
     - Port: 3306 (default)
     - Check "Open Windows Firewall port for network access"
   
   - **Authentication Method:**
     - Use Strong Password Encryption (Recommended)
   
   - **Accounts and Roles:**
     - Set root password (REMEMBER THIS!)
     - Example: `root123` (for development only)
     - Optionally add a user account

   - **Windows Service:**
     - Service Name: MySQL80
     - Check "Start the MySQL Server at System Startup"
     - Run Windows Service as: Standard System Account

4. **Complete Installation**
   - Click "Execute" to apply configuration
   - Click "Finish"

### macOS

1. **Using Homebrew (Recommended)**
   ```bash
   # Install Homebrew if not installed
   /bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
   
   # Install MySQL
   brew install mysql
   
   # Start MySQL service
   brew services start mysql
   
   # Secure installation (set root password)
   mysql_secure_installation
   ```

2. **Using DMG Installer**
   - Download from: https://dev.mysql.com/downloads/mysql/
   - Choose macOS DMG Archive
   - Double-click the `.dmg` file
   - Follow installation wizard
   - Note the temporary root password shown
   - Change root password:
     ```bash
     mysql -u root -p
     ALTER USER 'root'@'localhost' IDENTIFIED BY 'your_new_password';
     ```

### Linux (Ubuntu/Debian)

```bash
# Update package index
sudo apt update

# Install MySQL Server
sudo apt install mysql-server

# Start MySQL service
sudo systemctl start mysql

# Enable MySQL to start on boot
sudo systemctl enable mysql

# Secure installation
sudo mysql_secure_installation
```

### Linux (Fedora/RHEL/CentOS)

```bash
# Install MySQL Server
sudo dnf install mysql-server

# Start and enable MySQL
sudo systemctl start mysqld
sudo systemctl enable mysqld

# Get temporary root password
sudo grep 'temporary password' /var/log/mysqld.log

# Secure installation
sudo mysql_secure_installation
```

---

## Creating the Database

### Method 1: Using SQL Script (Recommended)

1. **Navigate to project directory**
   ```bash
   cd shuttle-management
   ```

2. **Run the setup script**
   ```bash
   mysql -u root -p < setup_database.sql
   ```
   
3. **Enter your MySQL root password when prompted**

4. **Verify database creation**
   ```bash
   mysql -u root -p -e "SHOW DATABASES;"
   ```
   You should see `shuttle_management` in the list.

### Method 2: Using MySQL Workbench

1. **Open MySQL Workbench**
2. **Connect to your local MySQL server**
   - Click on "Local instance MySQL80" (or similar)
   - Enter root password
3. **Create the database**
   - Click on "Create new schema" icon (cylinder with plus sign)
   - Schema Name: `shuttle_management`
   - Charset: `utf8mb4`
   - Collation: `utf8mb4_general_ci`
   - Click "Apply"
4. **Verify**
   - Refresh the schemas list
   - You should see `shuttle_management`

### Method 3: Using Command Line

1. **Connect to MySQL**
   ```bash
   mysql -u root -p
   ```

2. **Create the database**
   ```sql
   CREATE DATABASE shuttle_management;
   ```

3. **Verify**
   ```sql
   SHOW DATABASES;
   USE shuttle_management;
   ```

4. **Exit**
   ```sql
   EXIT;
   ```

---

## Configuring the Application

### Step 1: Update Database Credentials

Open `src/main/java/com/shuttle/db/DatabaseManager.java` and update these lines:

```java
private static final String DB_HOST = "localhost";      // Change if MySQL is on another server
private static final String DB_PORT = "3306";           // Change if using different port
private static final String DB_NAME = "shuttle_management";
private static final String DB_USER = "root";           // Change if using different user
private static final String DB_PASSWORD = "your_password_here"; // SET YOUR PASSWORD!
```

**Important:** Replace `"your_password_here"` with your actual MySQL root password.

### Step 2: Test Connection

You can test the connection before building:

```bash
mysql -h localhost -P 3306 -u root -p shuttle_management
```

If successful, you'll see:
```
Welcome to the MySQL monitor.
Database changed
mysql>
```

### Step 3: Build the Application

```bash
mvn clean package
```

---

## Verification

### Check MySQL Service Status

**Windows:**
```cmd
# Open Services (services.msc)
# Look for "MySQL80" - Status should be "Running"

# Or use command line:
sc query MySQL80
```

**macOS:**
```bash
brew services list | grep mysql
# Should show: mysql started
```

**Linux:**
```bash
sudo systemctl status mysql
# Should show: active (running)
```

### Test Database Connection

```bash
mysql -u root -p shuttle_management -e "SELECT 'Connection successful!' AS message;"
```

### Verify Tables Creation

After running the application once:

```bash
mysql -u root -p shuttle_management -e "SHOW TABLES;"
```

You should see:
```
+------------------------------+
| Tables_in_shuttle_management |
+------------------------------+
| bookings                     |
| drivers                      |
| trip_logs                    |
| users                        |
| vehicles                     |
+------------------------------+
```

### Check Sample Data

```bash
mysql -u root -p shuttle_management -e "SELECT * FROM users;"
```

You should see admin and dispatcher1 users.

---

## Troubleshooting

### Problem: "Can't connect to MySQL server"

**Solution:**
1. Check if MySQL is running:
   ```bash
   # Windows
   sc query MySQL80
   
   # macOS
   brew services list
   
   # Linux
   sudo systemctl status mysql
   ```

2. Start MySQL if not running:
   ```bash
   # Windows
   net start MySQL80
   
   # macOS
   brew services start mysql
   
   # Linux
   sudo systemctl start mysql
   ```

### Problem: "Access denied for user 'root'@'localhost'"

**Solution:**
1. Verify password in `DatabaseManager.java` matches MySQL root password
2. Reset MySQL root password if forgotten:

   **Windows/macOS/Linux:**
   ```bash
   # Stop MySQL
   # Windows: net stop MySQL80
   # macOS: brew services stop mysql
   # Linux: sudo systemctl stop mysql
   
   # Start in safe mode and reset password
   # (Instructions vary by OS - consult MySQL documentation)
   ```

### Problem: "Unknown database 'shuttle_management'"

**Solution:**
```bash
mysql -u root -p -e "CREATE DATABASE shuttle_management;"
```

### Problem: "Communications link failure"

**Solution:**
1. Check if port 3306 is not blocked by firewall
2. Verify MySQL is listening on port 3306:
   ```bash
   # Windows
   netstat -an | findstr 3306
   
   # macOS/Linux
   netstat -an | grep 3306
   ```

### Problem: "The driver has not received any packets from the server"

**Solution:**
1. Increase connection timeout in `DatabaseManager.java`:
   ```java
   private static final String DB_URL = String.format(
       "jdbc:mysql://%s:%s/%s?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&connectTimeout=60000",
       DB_HOST, DB_PORT, DB_NAME
   );
   ```

### Problem: "Table doesn't exist" errors

**Solution:**
1. Drop and recreate the database:
   ```sql
   DROP DATABASE shuttle_management;
   CREATE DATABASE shuttle_management;
   ```
2. Run the application again - tables will be created automatically

### Problem: "Too many connections"

**Solution:**
1. Increase max connections in MySQL:
   ```sql
   SET GLOBAL max_connections = 200;
   ```

2. Or restart MySQL:
   ```bash
   # Windows
   net stop MySQL80 && net start MySQL80
   
   # macOS
   brew services restart mysql
   
   # Linux
   sudo systemctl restart mysql
   ```

---

## MySQL Workbench (Optional GUI Tool)

### Installation

**All Platforms:**
- Download from: https://dev.mysql.com/downloads/workbench/
- Install following the wizard

### Using Workbench

1. **Connect to Database**
   - Open MySQL Workbench
   - Click on your local MySQL connection
   - Enter root password

2. **View Tables**
   - Expand "shuttle_management" schema
   - Click on "Tables"
   - Double-click any table to browse data

3. **Run Queries**
   - Click "SQL+" icon to open new query tab
   - Write and execute SQL queries

4. **Import/Export**
   - Right-click database → Data Export (backup)
   - Right-click database → Data Import (restore)

---

## Production Deployment Notes

For production deployment, consider these security improvements:

1. **Create dedicated database user** (don't use root):
   ```sql
   CREATE USER 'shuttle_app'@'localhost' IDENTIFIED BY 'strong_password_here';
   GRANT ALL PRIVILEGES ON shuttle_management.* TO 'shuttle_app'@'localhost';
   FLUSH PRIVILEGES;
   ```

2. **Use environment variables** for credentials:
   ```java
   private static final String DB_USER = System.getenv("DB_USER");
   private static final String DB_PASSWORD = System.getenv("DB_PASSWORD");
   ```

3. **Enable SSL** for remote connections
4. **Regular backups**:
   ```bash
   mysqldump -u root -p shuttle_management > backup_$(date +%Y%m%d).sql
   ```

5. **Update MySQL regularly** for security patches

---

## Quick Reference

### Common MySQL Commands

```sql
-- Show all databases
SHOW DATABASES;

-- Use database
USE shuttle_management;

-- Show tables
SHOW TABLES;

-- Describe table structure
DESCRIBE users;

-- Show table data
SELECT * FROM users;

-- Count records
SELECT COUNT(*) FROM bookings;

-- Delete all data (keep structure)
TRUNCATE TABLE trip_logs;

-- Drop database
DROP DATABASE shuttle_management;

-- Create database
CREATE DATABASE shuttle_management;
```

### Connection String Format

```
jdbc:mysql://host:port/database?parameters
```

Example:
```
jdbc:mysql://localhost:3306/shuttle_management?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
```

---

**You're now ready to use the Shuttle Management System with MySQL!**

For application usage instructions, see `QUICKSTART.md`.