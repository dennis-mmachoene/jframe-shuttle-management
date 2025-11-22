# Shuttle Management System

A comprehensive desktop application for managing shuttle/taxi bookings, vehicle tracking, driver assignments, and generating reports with PDF invoices.

## Features

### Core Functionality
- **Passenger Bookings**: Create, view, edit, and cancel bookings with auto-calculated fares
- **Driver & Vehicle Management**: Complete CRUD operations for drivers and vehicles
- **Real-time Vehicle Tracking**: Interactive map panel with vehicle simulation using javax.swing.Timer
- **Automatic Driver Assignment**: Algorithm to assign closest available driver/vehicle to bookings
- **Income Reports & Dashboard**: Visual charts showing revenue trends and vehicle utilization
- **PDF Invoice Generation**: Professional invoices with company branding using iText 7
- **CSV Data Export**: Export bookings and trip logs to CSV format
- **Role-based Authentication**: Dispatcher and Manager roles with BCrypt password hashing

### Technical Stack
- **Java**: 11+ compatible
- **GUI Framework**: Swing (JFrame, JPanel) with layout managers
- **Build Tool**: Maven
- **Database**: MySQL 8.0+
- **PDF Library**: iText 7
- **Charts**: JFreeChart
- **Password Security**: BCrypt
- **CSV Export**: OpenCSV

## Project Structure

```
shuttle-management/
├── pom.xml
├── README.md
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── shuttle/
│       │           ├── Main.java
│       │           ├── entity/
│       │           │   ├── User.java
│       │           │   ├── Driver.java
│       │           │   ├── Vehicle.java
│       │           │   ├── Booking.java
│       │           │   └── TripLog.java
│       │           ├── dao/
│       │           │   ├── UserDAO.java
│       │           │   ├── DriverDAO.java
│       │           │   ├── VehicleDAO.java
│       │           │   ├── BookingDAO.java
│       │           │   └── TripLogDAO.java
│       │           ├── db/
│       │           │   └── DatabaseManager.java
│       │           ├── service/
│       │           │   ├── AuthenticationService.java
│       │           │   ├── BookingService.java
│       │           │   ├── VehicleSimulationService.java
│       │           │   ├── InvoiceGenerator.java
│       │           │   └── CSVExportService.java
│       │           └── ui/
│       │               ├── LoginFrame.java
│       │               ├── MainFrame.java
│       │               └── panels/
│       │                   ├── BookingsPanel.java
│       │                   ├── MapPanel.java
│       │                   ├── VehiclesDriversPanel.java
│       │                   ├── DashboardPanel.java
│       │                   └── ReportsPanel.java
│       └── resources/
│           └── db/
│               ├── schema.sql
│               └── seed.sql
└── target/
    └── shuttle-management-1.0.0.jar (after build)
```

## Building the Application

### Prerequisites
- Java Development Kit (JDK) 11 or later
- Maven 3.6 or later
- MySQL 8.0 or later installed and running

### Database Setup

1. **Install MySQL** (if not already installed)
   - Download from: https://dev.mysql.com/downloads/mysql/
   - Follow installation instructions for your OS

2. **Create the database**
   ```bash
   mysql -u root -p < setup_database.sql
   ```
   
   Or manually in MySQL:
   ```sql
   CREATE DATABASE IF NOT EXISTS shuttle_management;
   ```

3. **Configure database connection**
   - Edit `src/main/java/com/shuttle/db/DatabaseManager.java`
   - Update these constants if needed:
     ```java
     private static final String DB_HOST = "localhost";
     private static final String DB_PORT = "3306";
     private static final String DB_NAME = "shuttle_management";
     private static final String DB_USER = "root";
     private static final String DB_PASSWORD = "your_password"; // SET YOUR PASSWORD
     ```

### Build Steps

1. **Clone or extract the project**
   ```bash
   cd shuttle-management
   ```

2. **Compile and package**
   ```bash
   mvn clean package
   ```

3. **The fat JAR will be created at:**
   ```
   target/shuttle-management-1.0.0.jar
   ```

## Running the Application

### From Command Line
```bash
java -jar target/shuttle-management-1.0.0.jar
```

### From IDE
Run the `com.shuttle.Main` class directly

### Double-click (Windows/Mac/Linux)
After building, you can double-click the JAR file if your system is configured to run JAR files with Java.

## Default Credentials

The application comes with pre-seeded user accounts:

| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | Manager |
| dispatcher1 | admin123 | Dispatcher |

**Note**: Passwords are hashed using BCrypt in the database.

## User Guide

### 1. Login Screen
- Enter your username and password
- Click "Login" or press Enter
- Redirected to main application based on role

### 2. Bookings Tab
- **Create New Booking**: Click "New Booking" button
  - Fill in passenger details, pickup/dropoff locations with coordinates
  - System auto-calculates fare based on distance
- **Assign Driver/Vehicle**: Select a booking and click "Assign Driver/Vehicle"
  - Choose manually or use "Auto-Assign Closest" feature
- **Complete Booking**: Mark confirmed bookings as completed
- **Cancel Booking**: Cancel pending bookings (releases assigned resources)
- **Filter**: Use status filter to view specific booking states

### 3. Map & Tracking Tab
- **Vehicle Visualization**: See all vehicles on a 2D coordinate map
  - Blue circles: Idle vehicles
  - Green circles: Vehicles on trips (with destination line)
  - Orange circles: Vehicles in service
- **Simulation Controls**:
  - Start/Pause simulation
  - Adjust speed multiplier (0.5x to 5x)
- **Vehicle Info**: Click on any vehicle marker to see details
- **Active Trips**: Right panel shows current confirmed bookings

### 4. Vehicles & Drivers Tab
- **Vehicles Section**:
  - Add new vehicles with registration, capacity, color, position
  - Edit vehicle details and status
  - Delete vehicles (when not assigned to active bookings)
- **Drivers Section**:
  - Add new drivers with name, phone, license number
  - Edit driver information and availability status
  - Delete drivers (when not assigned to active bookings)

### 5. Dashboard Tab (Manager Only)
- **KPIs**: View key metrics
  - Total revenue for selected period
  - Total trips completed
  - Active trips count
  - Vehicle utilization percentage
- **Charts**:
  - Revenue trend line chart
  - Vehicle status distribution pie chart
- **Date Range Filter**: Last 7/30/90 days or All Time

### 6. Reports Tab (Manager Only)
- **Report Types**:
  - Completed Bookings
  - All Bookings
  - Trip Logs
- **Date Range Selection**: Use date spinners to select period
- **Export to CSV**: Download selected report data
- **Generate Invoice**: Select a booking and generate PDF invoice
  - Includes company header, passenger details, trip info, fare breakdown with tax

## Database Schema

### Tables
- **users**: System users with authentication
- **drivers**: Driver information and availability
- **vehicles**: Vehicle fleet with real-time positions
- **bookings**: Passenger bookings with pickup/dropoff details
- **trip_logs**: Completed trip records for reporting

### Relationships
- Bookings reference drivers and vehicles (many-to-one)
- Trip logs reference bookings, drivers, and vehicles

## Fare Calculation

The system uses a distance-based fare calculation:
- Base Fare: $5.00
- Rate per Unit Distance: $0.50
- Seat Multiplier: Additional 20% per extra passenger

Formula: `Fare = BASE_FARE + (distance × RATE_PER_UNIT) × (1 + (seats - 1) × 0.2)`

## Vehicle Simulation

- Uses `javax.swing.Timer` with 100ms ticks
- Vehicles move in straight lines toward destinations at configured speeds
- Speed multiplier allows faster/slower simulation
- Positions updated in real-time on map and in database
- Vehicle status changes automatically when reaching destination

## Security

- Passwords hashed using BCrypt with cost factor 10
- Session-based authentication (not persistent across restarts)
- Role-based access control:
  - Dispatchers: Can manage bookings, view map, manage vehicles/drivers
  - Managers: All dispatcher permissions + dashboard and reports

## Troubleshooting

### Application won't start
- Ensure Java 11+ is installed: `java -version`
- Check if JAR file is not corrupted: Re-build with `mvn clean package`

### Database errors
- Ensure MySQL is running: 
  ```bash
  # Linux
  sudo systemctl status mysql
  # macOS
  brew services list
  # Windows
  Check Services app for "MySQL80"
  ```
- Check connection settings in `DatabaseManager.java`
- Verify MySQL username and password
- Ensure database `shuttle_management` exists

### PDF generation fails
- Ensure you have write permissions in the application directory
- Check that iText dependencies are included in JAR

### Map not updating
- Click "Start Simulation" button
- Check if there are vehicles with "OnTrip" status and destinations set

## Development

### Running Tests
```bash
mvn test
```

### Clean Build
```bash
mvn clean
```

### Generate Javadoc
```bash
mvn javadoc:javadoc
```

### IDE Setup
1. Import as Maven project
2. Set Java SDK to 11+
3. Maven will download dependencies automatically
4. Run `Main.java` class

## Future Enhancements

Potential improvements for the system:
- Real GPS integration for actual vehicle tracking
- SMS/Email notifications for passengers
- Payment gateway integration
- Mobile app for drivers
- Route optimization algorithms
- Multi-tenant support for multiple shuttle companies
- Web-based admin interface
- Real-time analytics dashboard with WebSocket updates

## License

This is an educational project developed for academic purposes.

## Support

For issues or questions about the application:
1. Check this README for common solutions
2. Review console output for error messages
3. Ensure all dependencies are properly installed

---

**Built with Java Swing for desktop deployment**
**Final Year Project - Shuttle Management System**