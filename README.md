# Smart Timetable Generator - Database Version

A complete Core Java console application that generates conflict-free weekly class schedules by connecting to MySQL database.

## Features

- ✅ **Database-Driven**: All data loaded from MySQL database
- ✅ **Conflict-Free Scheduling**: No faculty or time slot conflicts
- ✅ **Duration Matching**: Courses matched to appropriate time slot durations
- ✅ **Online/Offline Support**: Handles both classroom and online courses
- ✅ **Persistent Storage**: Save and load timetables from database
- ✅ **Smart Validation**: Automatic requirement checking

## Prerequisites

1. **MySQL Server** (8.0 or later)
2. **MySQL Workbench** (for database management)
3. **MySQL JDBC Driver** (`mysql-connector-j-9.1.0.jar`)

## Quick Setup

### 1. Create Database Tables

Run this SQL in MySQL Workbench:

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

-- Insert sample data
INSERT INTO faculty (faculty_id, name) VALUES
('F001', 'Dr. Smith'), ('F002', 'Dr. Johnson'), ('F003', 'Prof. Williams'),
('F004', 'Dr. Brown'), ('F005', 'Prof. Davis');

INSERT INTO rooms (room_id, capacity) VALUES
('R001', 60), ('R002', 80), ('R003', 100), ('R004', 50), ('R005', 120);

INSERT INTO meeting_links (link_id, url) VALUES
('M001', 'https://meet.google.com/abc-defg-hij'),
('M002', 'https://zoom.us/j/123456789'),
('M003', 'https://teams.microsoft.com/l/meetup-join/xyz'),
('M004', 'https://meet.google.com/xyz-uvw-rst'),
('M005', 'https://zoom.us/j/987654321');

INSERT INTO time_slots (day, start_hour, end_hour) VALUES
('Monday', 9, 10), ('Monday', 10, 11), ('Monday', 11, 12),
('Tuesday', 9, 10), ('Tuesday', 10, 11), ('Tuesday', 11, 12),
('Wednesday', 9, 10), ('Wednesday', 10, 11), ('Wednesday', 11, 12),
('Monday', 14, 16), ('Tuesday', 14, 16), ('Wednesday', 14, 16),
('Thursday', 9, 12), ('Friday', 9, 12);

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

### 2. Configure Database Connection

Edit `DatabaseManager.java` and update:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/smart_timetable";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "your_password";
```

### 3. Compile and Run

```bash
# Compile
javac -cp "mysql-connector-j-9.1.0.jar" *.java

# Run
java -cp ".;mysql-connector-j-9.1.0.jar" SmartTimetableApp
```

## Usage

### Main Menu Options:

1. **Reload Data from Database** - Fresh data load
2. **Generate Timetable** - Create conflict-free schedule
3. **Display Timetable** - View generated schedule
4. **Display Statistics** - Course/faculty analytics
5. **Database Statistics** - Table counts and overview
6. **Show Time Slot Compatibility** - Duration matching
7. **Save Timetable to Database** - Persist schedule
8. **Load Saved Timetable** - Retrieve saved schedule
9. **Exit** - Close application

### Typical Workflow:

1. **Start Application** - Loads data automatically
2. **Check Compatibility** (Option 6) - See course-time slot matching
3. **Generate Timetable** (Option 2) - Create schedule
4. **Display Timetable** (Option 3) - View results
5. **Save Timetable** (Option 7) - Store in database

## Project Structure

```
SmartTimetableGenerator/
├── SmartTimetableApp.java      # Main application
├── DatabaseManager.java        # Database operations
├── TimetableGenerator.java     # Scheduling algorithm
├── Faculty.java               # Faculty model
├── Course.java                # Course model
├── Room.java                  # Room model
├── MeetingLink.java           # Meeting link model
├── TimeSlot.java              # Time slot model
├── ScheduleEntry.java         # Schedule entry model
├── mysql-connector-j-9.1.0.jar # MySQL JDBC driver
└── README.md                  # This file
```

## Key Features

- **No Manual Input**: All data comes from database
- **Smart Scheduling**: Greedy algorithm for optimal assignment
- **Conflict Prevention**: No faculty or time slot conflicts
- **Duration Validation**: Exact course-time slot duration matching
- **Resource Management**: Efficient room and meeting link usage
- **Persistent Storage**: Save and retrieve timetables

## Troubleshooting

### Common Issues:

1. **Connection Failed**
   - Check MySQL server is running
   - Verify database credentials
   - Ensure database exists

2. **Class Not Found**
   - Make sure MySQL JDBC driver is in classpath
   - Check JAR file is in project directory

3. **No Data Loaded**
   - Verify tables exist in database
   - Check sample data is inserted
   - Run SQL scripts in MySQL Workbench

## Sample Output

```
====================================================================================================
                           SMART TIMETABLE
====================================================================================================
Course ID       | Course Name          | Faculty         | Location   | Time Slot
----------------------------------------------------------------------------------------------------
C001            | Mathematics          | Dr. Smith       | R001       | Monday 09:00-10:00
C002            | Physics              | Dr. Johnson     | R002       | Monday 10:00-11:00
C003            | Chemistry            | Prof. Williams  | R003       | Monday 11:00-12:00
====================================================================================================
Total scheduled courses: 3
```

## License

This project is for educational purposes. Feel free to modify and use as needed.