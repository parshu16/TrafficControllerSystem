
# Traffic Controller System

## Project Overview
The Traffic Controller System is a Java-based desktop application that simulates traffic signals at a four-road intersection. It manages traffic signal changes automatically and provides priority to emergency vehicles such as ambulances, fire trucks, and police vehicles.

The application uses JavaFX for its graphical user interface and MySQL for storing traffic and emergency history.

## Features
- Four-road traffic signal simulation (North, South, East, West).
- Automatic traffic signal switching.
- GREEN, YELLOW, and RED signal states.
- Emergency vehicle priority management.
- Emergency vehicle detection and road selection.
- Countdown timer for traffic signals.
- Start and Stop simulation controls.
- Traffic signal history.
- Emergency request history.
- MySQL database integration.

## Technologies Used
- Java
- JavaFX
- MySQL
- JDBC
- Maven
- IntelliJ IDEA

## Project Architecture
The project follows a layered architecture:

- **Model:** Represents traffic lights, roads, and emergency vehicles.
- **Controller:** Manages traffic signal operations.
- **Service:** Handles traffic simulation and emergency priority logic.
- **DAO:** Performs database operations.
- **Util:** Manages MySQL database connectivity.
- **Main Application:** Provides the JavaFX dashboard.

## Database Setup

Create a MySQL database:

```sql
CREATE DATABASE traffic_controller_db;
```

Create the traffic logs table:

```sql
CREATE TABLE traffic_logs (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    road_name VARCHAR(20),
    signal_state VARCHAR(10),
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

Create the emergency logs table:

```sql
CREATE TABLE emergency_logs (
    emergency_id INT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id INT,
    vehicle_type VARCHAR(30),
    road_name VARCHAR(20),
    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

Configure your MySQL username and password in `DBConnection.java` before running the application.

## How to Run
1. Install JDK 24 or a compatible JDK.
2. Install MySQL Server.
3. Create the database and tables using the SQL commands above.
4. Open the project in IntelliJ IDEA.
5. Reload the Maven dependencies.
6. Run the application using the Maven `javafx:run` goal.

## Future Enhancements
- Real-time vehicle detection using sensors.
- AI-based traffic prediction.
- Web-based traffic monitoring dashboard.
- Multiple emergency vehicle handling.
- Traffic density-based signal optimization.

## Author
Java Developer | Computer Science and Engineering
