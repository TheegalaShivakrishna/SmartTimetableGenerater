# MySQL Connection Setup Guide

This guide will help you connect the Smart Timetable Generator to your existing MySQL database.

## Prerequisites

- MySQL Server 8.0 or later
- MySQL Workbench (optional, for database management)
- Java 8 or later
- MySQL JDBC Driver (`mysql-connector-j-9.1.0.jar`)

## Step 1: Database Setup

### Option A: Using MySQL Workbench (Recommended)

1. **Open MySQL Workbench**
2. **Connect to your MySQL server**
3. **Create the database and tables** by running this SQL:

```sql
-- Create database
CREATE DATABASE IF NOT EXISTS smart_timetable;
USE smart_timetable;

-- Faculty table
CREATE TABLE IF NOT EXISTS faculty (
    faculty_id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Rooms table
CREATE TABLE IF NOT EXISTS rooms (
    room_id VARCHAR(20) PRIMARY KEY,
    capacity INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Meeting links table
CREATE TABLE IF NOT EXISTS meeting_links (
    link_id VARCHAR(50) PRIMARY KEY,
    url VARCHAR(500) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Time slots table
CREATE TABLE IF NOT EXISTS time_slots (
    slot_id INT AUTO_INCREMENT PRIMARY KEY,
    day VARCHAR(20) NOT NULL,
    start_hour INT NOT NULL,
    end_hour INT NOT NULL,
    duration INT GENERATED ALWAYS AS (end_hour - start_hour) STORED,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_slot (day, start_hour, end_hour)
);

-- Courses table
CREATE TABLE IF NOT EXISTS courses (
    course_id VARCHAR(20) PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    duration INT NOT NULL,
    faculty_id VARCHAR(20) NOT NULL,
    is_online BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id) ON DELETE CASCADE
);

-- Schedule entries table
CREATE TABLE IF NOT EXISTS schedule_entries (
    entry_id INT AUTO_INCREMENT PRIMARY KEY,
    course_id VARCHAR(20) NOT NULL,
    location_type ENUM('room', 'meeting_link') NOT NULL,
    location_id VARCHAR(50) NOT NULL,
    slot_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE,
    FOREIGN KEY (slot_id) REFERENCES time_slots(slot_id) ON DELETE CASCADE
);
```

### Option B: Using Command Line

```bash
# Connect to MySQL
mysql -u root -p

# Run the SQL commands above
```

## Step 2: Insert Sample Data

Run this SQL to insert sample data:

```sql
USE smart_timetable;

-- Insert sample faculty
INSERT INTO faculty (faculty_id, name) VALUES
('F001', 'Dr. Smith'), 
('F002', 'Dr. Johnson'), 
('F003', 'Prof. Williams'),
('F004', 'Dr. Brown'), 
('F005', 'Prof. Davis');

-- Insert sample rooms
INSERT INTO rooms (room_id, capacity) VALUES
('R001', 60), 
('R002', 80), 
('R003', 100), 
('R004', 50), 
('R005', 120);

-- Insert sample meeting links
INSERT INTO meeting_links (link_id, url) VALUES
('M001', 'https://meet.google.com/abc-defg-hij'),
('M002', 'https://zoom.us/j/123456789'),
('M003', 'https://teams.microsoft.com/l/meetup-join/xyz'),
('M004', 'https://meet.google.com/xyz-uvw-rst'),
('M005', 'https://zoom.us/j/987654321');

-- Insert sample time slots
INSERT INTO time_slots (day, start_hour, end_hour) VALUES
('Monday', 9, 10), ('Monday', 10, 11), ('Monday', 11, 12),
('Tuesday', 9, 10), ('Tuesday', 10, 11), ('Tuesday', 11, 12),
('Wednesday', 9, 10), ('Wednesday', 10, 11), ('Wednesday', 11, 12),
('Monday', 14, 16), ('Tuesday', 14, 16), ('Wednesday', 14, 16),
('Thursday', 9, 12), ('Friday', 9, 12);

-- Insert sample courses
INSERT INTO courses (course_id, course_name, duration, faculty_id, is_online) VALUES
('C001', 'Mathematics', 1, 'F001', FALSE),
('C002', 'Physics', 1, 'F002', FALSE),
('C003', 'Chemistry', 1, 'F003', FALSE),
('C004', 'English Literature', 1, 'F004', TRUE),
('C005', 'History', 1, 'F005', TRUE),
('C006', 'Advanced Mathematics', 2, 'F001', FALSE),
('C007', 'Computer Science', 2, 'F002', FALSE),
('C008', 'Data Structures', 2, 'F003', TRUE),
('C009', 'Software Engineering', 3, 'F004', FALSE),
('C010', 'Database Systems', 3, 'F005', TRUE);
```

## Step 3: Configure Database Connection

### Edit DatabaseManager.java

Open `DatabaseManager.java` and update the connection details:

```java
public class DatabaseManager {
    // Update these values according to your MySQL setup
    private static final String DB_URL = "jdbc:mysql://localhost:3306/smart_timetable";
    private static final String DB_USER = "root";           // Your MySQL username
    private static final String DB_PASSWORD = "your_password"; // Your MySQL password
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    
    // ... rest of the code
}
```

### Common Connection Issues:

1. **Wrong Port**: Default MySQL port is 3306
2. **Wrong Host**: Use `localhost` for local MySQL server
3. **Wrong Credentials**: Check username and password
4. **Database Not Created**: Make sure `smart_timetable` database exists

## Step 4: Download MySQL JDBC Driver

### Option A: Download from Official Site
1. Go to [MySQL Connector/J Downloads](https://dev.mysql.com/downloads/connector/j/)
2. Download `mysql-connector-j-9.1.0.jar`
3. Place it in your project directory

### Option B: Using Maven (if using Maven)
```xml
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <version>9.1.0</version>
</dependency>
```

## Step 5: Compile and Run

### Compile the Project
```bash
# Windows
javac -cp "mysql-connector-j-9.1.0.jar" *.java

# Linux/Mac
javac -cp "mysql-connector-j-9.1.0.jar" *.java
```

### Run the Application
```bash
# Windows
java -cp ".;mysql-connector-j-9.1.0.jar" SmartTimetableApp

# Linux/Mac
java -cp ".:mysql-connector-j-9.1.0.jar" SmartTimetableApp
```

## Step 6: Test the Connection

When you run the application, you should see:

```
✅ Database 'smart_timetable' created/verified successfully!
✅ Database connection established successfully!
============================================================
        SMART TIMETABLE GENERATOR
============================================================

--- LOADING DATA FROM DATABASE ---
✅ Data loaded successfully from database:
   📚 Courses: 10
   👨‍🏫 Faculty: 5
   🏢 Rooms: 5
   🔗 Meeting Links: 5
   ⏰ Time Slots: 14
```

## Troubleshooting

### Connection Failed
```
❌ Database connection failed: Access denied for user 'root'@'localhost'
```
**Solution**: Check your MySQL username and password in `DatabaseManager.java`

### Class Not Found
```
Exception in thread "main" java.lang.ClassNotFoundException: com.mysql.cj.jdbc.Driver
```
**Solution**: Make sure `mysql-connector-j-9.1.0.jar` is in your project directory and included in classpath

### Database Not Found
```
❌ Database connection failed: Unknown database 'smart_timetable'
```
**Solution**: Run the SQL commands to create the database and tables

### Port Issues
```
❌ Database connection failed: Connection refused
```
**Solution**: 
1. Check if MySQL server is running
2. Verify the port number (default: 3306)
3. Check firewall settings

## Verification Commands

### Check MySQL Status
```bash
# Windows
net start mysql

# Linux/Mac
sudo systemctl status mysql
```

### Test MySQL Connection
```bash
mysql -u root -p -h localhost -P 3306
```

### Check Database
```sql
SHOW DATABASES;
USE smart_timetable;
SHOW TABLES;
SELECT COUNT(*) FROM faculty;
SELECT COUNT(*) FROM courses;
```

## Next Steps

Once the connection is working:

1. **Run the application**: `java -cp ".;mysql-connector-j-9.1.0.jar" SmartTimetableApp`
2. **Load data**: Choose option 1 to reload data from database
3. **Check compatibility**: Choose option 6 to see course-time slot matching
4. **Generate timetable**: Choose option 2 to create schedule
5. **Display results**: Choose option 3 to view timetable
6. **Save timetable**: Choose option 7 to store in database

## Support

If you encounter issues:

1. Check MySQL server is running
2. Verify database credentials
3. Ensure all tables are created
4. Check JDBC driver is in classpath
5. Verify sample data is inserted

The application will automatically create the database if it doesn't exist, but you need to ensure the MySQL server is accessible with the provided credentials.
