# Database Connection Guide

## Step 1: Create Tables in Your MySQL Database

Since you've already created the database in MySQL Workbench, you need to create the required tables. Run this SQL script in your MySQL Workbench:

```sql
-- Create the required tables in your existing database
USE your_database_name; -- Replace with your actual database name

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

-- Schedule entries table (generated timetable)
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

-- Indexes for better performance
CREATE INDEX idx_courses_faculty ON courses(faculty_id);
CREATE INDEX idx_courses_duration ON courses(duration);
CREATE INDEX idx_courses_online ON courses(is_online);
CREATE INDEX idx_time_slots_duration ON time_slots(duration);
CREATE INDEX idx_schedule_course ON schedule_entries(course_id);
CREATE INDEX idx_schedule_slot ON schedule_entries(slot_id);
```

## Step 2: Insert Sample Data

After creating the tables, insert some sample data:

```sql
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
-- 1-hour slots
('Monday', 9, 10),
('Monday', 10, 11),
('Monday', 11, 12),
('Tuesday', 9, 10),
('Tuesday', 10, 11),
('Tuesday', 11, 12),
('Wednesday', 9, 10),
('Wednesday', 10, 11),
('Wednesday', 11, 12),
-- 2-hour slots
('Monday', 14, 16),
('Tuesday', 14, 16),
('Wednesday', 14, 16),
-- 3-hour slots
('Thursday', 9, 12),
('Friday', 9, 12);

-- Insert sample courses
INSERT INTO courses (course_id, course_name, duration, faculty_id, is_online) VALUES
-- 1-hour courses
('C001', 'Mathematics', 1, 'F001', FALSE),
('C002', 'Physics', 1, 'F002', FALSE),
('C003', 'Chemistry', 1, 'F003', FALSE),
('C004', 'English Literature', 1, 'F004', TRUE),
('C005', 'History', 1, 'F005', TRUE),
-- 2-hour courses
('C006', 'Advanced Mathematics', 2, 'F001', FALSE),
('C007', 'Computer Science', 2, 'F002', FALSE),
('C008', 'Data Structures', 2, 'F003', TRUE),
-- 3-hour courses
('C009', 'Software Engineering', 3, 'F004', FALSE),
('C010', 'Database Systems', 3, 'F005', TRUE);
```

## Step 3: Configure Java Application

### Update DatabaseManager.java

Edit the connection settings in `DatabaseManager.java`:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/YOUR_DATABASE_NAME";
private static final String DB_USER = "YOUR_USERNAME";
private static final String DB_PASSWORD = "YOUR_PASSWORD";
```

Replace:
- `YOUR_DATABASE_NAME` with your actual database name
- `YOUR_USERNAME` with your MySQL username (usually "root")
- `YOUR_PASSWORD` with your MySQL password

## Step 4: MySQL JDBC Driver

✅ **Great!** I can see you already have `mysql-connector-j-9.1.0.jar` in your project directory. This is perfect and will work with the application.

## Step 5: Compile and Run

### Compile with MySQL Driver:
```bash
javac -cp "mysql-connector-j-9.1.0.jar" *.java
```

### Run the Application:
```bash
java -cp ".;mysql-connector-j-9.1.0.jar" SmartTimetableAppDB
```

## Step 6: Test Connection

When you run the application, you should see:
```
✅ Database connection established successfully!
```

If you see an error, check:
1. MySQL server is running
2. Database name is correct
3. Username/password are correct
4. MySQL JDBC driver is in the classpath

## Troubleshooting

### Common Issues:

1. **"Class not found" error**
   - Make sure `mysql-connector-java-8.0.33.jar` is in your project directory
   - Use the correct classpath when compiling and running

2. **"Connection refused" error**
   - Check if MySQL server is running
   - Verify the database name exists
   - Check if the port (3306) is correct

3. **"Access denied" error**
   - Verify username and password
   - Check if the user has access to the database

4. **"Unknown database" error**
   - Make sure the database exists in MySQL
   - Check the database name spelling

### Test Database Connection:

You can test your connection settings by running this simple test:

```java
// Create a simple test file: TestConnection.java
import java.sql.*;

public class TestConnection {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/YOUR_DATABASE_NAME";
        String user = "YOUR_USERNAME";
        String password = "YOUR_PASSWORD";
        
        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("✅ Connection successful!");
            conn.close();
        } catch (SQLException e) {
            System.out.println("❌ Connection failed: " + e.getMessage());
        }
    }
}
```

Compile and run:
```bash
javac -cp "mysql-connector-j-9.1.0.jar" TestConnection.java
java -cp ".;mysql-connector-j-9.1.0.jar" TestConnection
```
