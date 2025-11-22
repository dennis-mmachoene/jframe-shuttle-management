# Quick Start Guide - Shuttle Management System

This guide will help you get the application up and running in under 5 minutes.

## Prerequisites

Before you start, make sure you have:

1. **Java 11 or later** installed
   ```bash
   java -version
   ```
   Should show version 11 or higher.

2. **Maven 3.6 or later** installed
   ```bash
   mvn -version
   ```

3. **MySQL 8.0 or later** installed and running
   ```bash
   mysql --version
   ```

If you don't have these installed, download them from:
- Java: https://adoptium.net/
- Maven: https://maven.apache.org/download.cgi
- MySQL: https://dev.mysql.com/downloads/mysql/

**Important:** Before proceeding, complete the MySQL setup:
- See `MYSQL_SETUP.md` for detailed MySQL installation and configuration instructions
- Create the `shuttle_management` database
- Update credentials in `DatabaseManager.java`

## Installation Steps

### Option 1: Using Build Scripts (Recommended)

#### On Linux/Mac:
```bash
# Make scripts executable
chmod +x build.sh run.sh

# Build the application
./build.sh

# Run the application
./run.sh
```

#### On Windows:
```batch
REM Build the application
build.bat

REM Run the application
run.bat
```

### Option 2: Using Maven Commands

```bash
# Clean and build
mvn clean package

# Run the application
java -jar target/shuttle-management-1.0.0.jar
```

## First Login

When the application starts, you'll see a login screen.

**Use these default credentials:**
- Username: `admin`
- Password: `admin123`
- Role: Manager (full access)

**Alternative account:**
- Username: `dispatcher1`
- Password: `admin123`
- Role: Dispatcher (limited access, no reports)

## Quick Tour

### 1. Create Your First Booking

1. Go to the **Bookings** tab
2. Click **New Booking**
3. Fill in the form:
   - Passenger Name: "John Doe"
   - Contact: "555-1234"
   - Pickup Location: "Downtown Mall"
   - Pickup X, Y: 100, 100
   - Dropoff Location: "Airport"
   - Dropoff X, Y: 400, 300
   - Seats: 2
   - Hours from now: 1
4. Click **Create Booking**
5. The fare will be calculated automatically!

### 2. Assign a Driver and Vehicle

1. Select your new booking from the table
2. Click **Assign Driver/Vehicle**
3. Choose a driver and vehicle from the dropdowns
4. Or click **Auto-Assign Closest** to let the system decide
5. Click **Assign**

### 3. Watch Vehicles Move on the Map

1. Go to the **Map & Tracking** tab
2. You'll see vehicles displayed on a grid
3. Click **Start Simulation** to begin
4. Vehicles assigned to trips will move toward their destinations
5. Try different speeds: 0.5x, 1x, 2x, 5x
6. Click on any vehicle to see its details

### 4. Manage Vehicles and Drivers

1. Go to **Vehicles & Drivers** tab
2. Add a new vehicle:
   - Click **Add Vehicle** (top section)
   - Enter registration number, capacity, color
   - Set initial position on map
   - Click **Save**
3. Add a new driver:
   - Click **Add Driver** (bottom section)
   - Enter name, phone, license number
   - Click **Save**

### 5. View Dashboard (Managers Only)

1. Go to **Dashboard** tab
2. See KPIs:
   - Total revenue
   - Total trips
   - Active trips
   - Vehicle utilization
3. View charts:
   - Revenue trend over time
   - Vehicle status distribution
4. Change date range to see different periods

### 6. Generate Reports and Invoices

1. Go to **Reports** tab
2. Select date range using the date spinners
3. Choose report type: Completed Bookings, All Bookings, or Trip Logs
4. Click **Load Report**
5. To export: Click **Export to CSV**
6. To generate invoice:
   - Select a booking from the table
   - Click **Generate Invoice**
   - A PDF will be created and you can open it

## Testing the Sample Data

The application comes with pre-loaded sample data:

- **5 Drivers**: Michael Johnson, Sarah Williams, David Brown, Emma Davis, James Wilson
- **5 Vehicles**: ABC-123 (Blue), XYZ-789 (Red), DEF-456 (Green), GHI-012 (Yellow), JKL-345 (White)
- **5 Bookings**: Mix of Pending, Confirmed, and Completed bookings

You can experiment with these before creating your own data.

## Common Tasks

### Complete a Booking
1. Go to Bookings tab
2. Filter by status: "Confirmed"
3. Select a booking
4. Click **Complete**

### Cancel a Booking
1. Select a booking
2. Click **Cancel**
3. Assigned resources will be automatically released

### Change Vehicle Status
1. Go to Vehicles & Drivers tab
2. Select a vehicle
3. Click **Edit**
4. Change status to Idle/OnTrip/Service
5. Click **Save**

### Set Driver to Off Duty
1. Go to Vehicles & Drivers tab
2. Select a driver
3. Click **Edit**
4. Change status to "OffDuty"
5. Click **Save**

## Simulation Controls

The Map & Tracking simulation can be controlled:

- **Start Simulation**: Vehicles begin moving
- **Pause Simulation**: Freeze all movement
- **Speed Control**: 
  - 0.5x = Half speed (slow motion)
  - 1x = Normal speed
  - 2x = Double speed
  - 5x = 5x speed (very fast)

## File Locations

After running the application, you'll find:

- **Database**: `shuttle.db` (SQLite database file)
- **Invoices**: `invoice_[ID]_[timestamp].pdf`
- **CSV Exports**: `bookings_export_[timestamp].csv` or `trip_logs_export_[timestamp].csv`

All files are created in the application's working directory.

## Troubleshooting

### "JAR file not found"
- Run `./build.sh` or `build.bat` first
- Check that `target/shuttle-management-1.0.0.jar` exists

### "Database locked"
- Only one instance can run at a time
- Close any existing application windows
- Check MySQL connection settings in `DatabaseManager.java`
- Ensure MySQL service is running:
  ```bash
  # Windows: net start MySQL80
  # macOS: brew services start mysql
  # Linux: sudo systemctl start mysql
  ```

### Vehicles not moving
- Click "Start Simulation" button
- Make sure vehicles have "OnTrip" status
- Assign a booking to a vehicle first

### Can't generate invoice
- Select a booking from the table first
- Only works with bookings (not trip logs)
- Check write permissions in application directory

## Next Steps

Now that you're familiar with the basics:

1. **Create real bookings** with actual passenger data
2. **Test the auto-assignment** feature to see closest vehicle selection
3. **Experiment with the simulation** at different speeds
4. **Generate reports** for different date ranges
5. **Export data** to CSV for external analysis
6. **Create invoices** for completed bookings

## Getting Help

If you encounter issues:

1. Check console output for error messages
2. Review the full `README.md` for detailed documentation
3. Ensure all dependencies are in the JAR (use Maven build)
4. Verify Java and Maven versions meet requirements

---

**Enjoy using the Shuttle Management System!**

*For your final year project success* 🎓