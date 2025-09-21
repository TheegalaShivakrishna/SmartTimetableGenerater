import java.sql.*;
import java.util.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/smart_timetable";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "shiva";
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    
    private Connection connection;
    
    public DatabaseManager() {
        try {
            Class.forName(DB_DRIVER);
            connectToDatabase();
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
        }
    }
    
    private void connectToDatabase() {
        try {
            // First connect to MySQL server without specific database
            String serverUrl = "jdbc:mysql://localhost:3306/";
            Connection serverConnection = DriverManager.getConnection(serverUrl, DB_USER, DB_PASSWORD);
            
            // Create database if it doesn't exist
            Statement stmt = serverConnection.createStatement();
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS smart_timetable");
            System.out.println("✅ Database 'smart_timetable' created/verified successfully!");
            
            serverConnection.close();
            
            // Now connect to the specific database
            this.connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("✅ Database connection established successfully!");
            
        } catch (SQLException e) {
            System.err.println("❌ Database connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
    
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
    
    public List<Faculty> loadAllFaculty() {
        List<Faculty> facultyList = new ArrayList<>();
        String query = "SELECT faculty_id, name FROM faculty ORDER BY faculty_id";
        
        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Faculty faculty = new Faculty(
                    rs.getString("faculty_id"),
                    rs.getString("name")
                );
                facultyList.add(faculty);
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading faculty: " + e.getMessage());
        }
        
        return facultyList;
    }
    
    public List<Course> loadAllCourses() {
        List<Course> courseList = new ArrayList<>();
        String query = "SELECT c.course_id, c.course_name, c.duration, c.is_online, " +
                      "f.faculty_id, f.name " +
                      "FROM courses c " +
                      "JOIN faculty f ON c.faculty_id = f.faculty_id " +
                      "ORDER BY c.course_id";
        
        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Faculty faculty = new Faculty(
                    rs.getString("faculty_id"),
                    rs.getString("name")
                );
                
                Course course = new Course(
                    rs.getString("course_id"),
                    rs.getString("course_name"),
                    rs.getInt("duration"),
                    faculty,
                    rs.getBoolean("is_online")
                );
                courseList.add(course);
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading courses: " + e.getMessage());
        }
        
        return courseList;
    }
    
    public List<Room> loadAllRooms() {
        List<Room> roomList = new ArrayList<>();
        String query = "SELECT room_id, capacity FROM rooms ORDER BY room_id";
        
        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Room room = new Room(
                    rs.getString("room_id"),
                    rs.getInt("capacity")
                );
                roomList.add(room);
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading rooms: " + e.getMessage());
        }
        
        return roomList;
    }
    
    public List<MeetingLink> loadAllMeetingLinks() {
        List<MeetingLink> linkList = new ArrayList<>();
        String query = "SELECT link_id, url FROM meeting_links ORDER BY link_id";
        
        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                MeetingLink link = new MeetingLink(
                    rs.getString("link_id"),
                    rs.getString("url")
                );
                linkList.add(link);
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading meeting links: " + e.getMessage());
        }
        
        return linkList;
    }
    
    public List<TimeSlot> loadAllTimeSlots() {
        List<TimeSlot> timeSlotList = new ArrayList<>();
        String query = "SELECT day, start_hour, end_hour FROM time_slots ORDER BY day, start_hour";
        
        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                TimeSlot timeSlot = new TimeSlot(
                    rs.getString("day"),
                    rs.getInt("start_hour"),
                    rs.getInt("end_hour")
                );
                timeSlotList.add(timeSlot);
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading time slots: " + e.getMessage());
        }
        
        return timeSlotList;
    }
    
    public boolean saveTimetable(List<ScheduleEntry> schedule) {
        if (schedule.isEmpty()) {
            System.out.println("No schedule entries to save!");
            return false;
        }
        
        try {
            // Clear existing schedule entries
            clearTimetable();
            
            String query = "INSERT INTO schedule_entries (course_id, location_type, location_id, slot_id) VALUES (?, ?, ?, ?)";
            
            try (PreparedStatement stmt = connection.prepareStatement(query)) {
                for (ScheduleEntry entry : schedule) {
                    stmt.setString(1, entry.getCourse().getCourseId());
                    
                    if (entry.getLocation() instanceof Room) {
                        stmt.setString(2, "room");
                        stmt.setString(3, ((Room) entry.getLocation()).getRoomId());
                    } else {
                        stmt.setString(2, "meeting_link");
                        stmt.setString(3, ((MeetingLink) entry.getLocation()).getLinkId());
                    }
                    
                    stmt.setInt(4, getSlotId(entry.getTimeSlot()));
                    
                    stmt.addBatch();
                }
                
                stmt.executeBatch();
                System.out.println("✅ Timetable saved to database successfully!");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error saving timetable: " + e.getMessage());
            return false;
        }
    }
    
    public List<ScheduleEntry> loadSavedTimetable() {
        List<ScheduleEntry> schedule = new ArrayList<>();
        String query = "SELECT se.course_id, se.location_type, se.location_id, " +
                      "ts.day, ts.start_hour, ts.end_hour, " +
                      "c.course_name, c.duration, c.is_online, " +
                      "f.faculty_id, f.name " +
                      "FROM schedule_entries se " +
                      "JOIN time_slots ts ON se.slot_id = ts.slot_id " +
                      "JOIN courses c ON se.course_id = c.course_id " +
                      "JOIN faculty f ON c.faculty_id = f.faculty_id " +
                      "ORDER BY ts.day, ts.start_hour";
        
        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                // Create faculty
                Faculty faculty = new Faculty(
                    rs.getString("faculty_id"),
                    rs.getString("name")
                );
                
                // Create course
                Course course = new Course(
                    rs.getString("course_id"),
                    rs.getString("course_name"),
                    rs.getInt("duration"),
                    faculty,
                    rs.getBoolean("is_online")
                );
                
                // Create time slot
                TimeSlot timeSlot = new TimeSlot(
                    rs.getString("day"),
                    rs.getInt("start_hour"),
                    rs.getInt("end_hour")
                );
                
                // Create location
                Object location;
                if ("room".equals(rs.getString("location_type"))) {
                    location = new Room(rs.getString("location_id"), 0); // Capacity not needed for display
                } else {
                    location = new MeetingLink(rs.getString("location_id"), "");
                }
                
                // Create schedule entry
                ScheduleEntry entry = new ScheduleEntry(course, location, timeSlot);
                schedule.add(entry);
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading saved timetable: " + e.getMessage());
        }
        
        return schedule;
    }
    
    public void clearTimetable() {
        String query = "DELETE FROM schedule_entries";
        
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.executeUpdate();
            System.out.println("Cleared existing timetable from database.");
        } catch (SQLException e) {
            System.err.println("Error clearing timetable: " + e.getMessage());
        }
    }
    
    private int getSlotId(TimeSlot timeSlot) {
        String query = "SELECT slot_id FROM time_slots WHERE day = ? AND start_hour = ? AND end_hour = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, timeSlot.getDay());
            stmt.setInt(2, timeSlot.getStartHour());
            stmt.setInt(3, timeSlot.getEndHour());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("slot_id");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting slot ID: " + e.getMessage());
        }
        
        return -1;
    }
    
    public Map<String, Integer> getDatabaseStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        
        String[] tables = {"faculty", "courses", "rooms", "meeting_links", "time_slots", "schedule_entries"};
        
        for (String table : tables) {
            String query = "SELECT COUNT(*) as count FROM " + table;
            
            try (PreparedStatement stmt = connection.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                
                if (rs.next()) {
                    stats.put(table, rs.getInt("count"));
                }
            } catch (SQLException e) {
                System.err.println("Error getting statistics for table " + table + ": " + e.getMessage());
                stats.put(table, 0);
            }
        }
        
        return stats;
    }
}
