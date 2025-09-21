import java.util.*;

public class SmartTimetableApp {
    private TimetableGenerator generator;
    private DatabaseManager dbManager;
    private Scanner scanner;
    
    public SmartTimetableApp() {
        this.generator = new TimetableGenerator();
        this.dbManager = new DatabaseManager();
        this.scanner = new Scanner(System.in);
    }
    
    public static void main(String[] args) {
        SmartTimetableApp app = new SmartTimetableApp();
        app.run();
    }
    
    public void run() {
        System.out.println("=".repeat(60));
        System.out.println("        SMART TIMETABLE GENERATOR");
        System.out.println("=".repeat(60));
        
        // Check database connection
        if (!dbManager.isConnected()) {
            System.out.println("❌ Cannot connect to database. Please check your MySQL connection.");
            System.out.println("Make sure MySQL server is running and credentials are correct.");
            return;
        }
        
        // Load data from database
        loadDataFromDatabase();
        
        while (true) {
            displayMenu();
            int choice = getChoice();
            
            switch (choice) {
                case 1:
                    loadDataFromDatabase();
                    break;
                case 2:
                    generateTimetable();
                    break;
                case 3:
                    displayTimetable();
                    break;
                case 4:
                    displayStatistics();
                    break;
                case 5:
                    displayDatabaseStatistics();
                    break;
                case 6:
                    showTimeSlotCompatibility();
                    break;
                case 7:
                    saveTimetableToDatabase();
                    break;
                case 8:
                    loadSavedTimetable();
                    break;
                case 9:
                    System.out.println("Thank you for using Smart Timetable Generator!");
                    dbManager.closeConnection();
                    return;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
            
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
        }
    }
    
    private void displayMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("                MAIN MENU");
        System.out.println("=".repeat(50));
        System.out.println("1. Reload Data from Database");
        System.out.println("2. Generate Timetable");
        System.out.println("3. Display Timetable");
        System.out.println("4. Display Statistics");
        System.out.println("5. Database Statistics");
        System.out.println("6. Show Time Slot Compatibility");
        System.out.println("7. Save Timetable to Database");
        System.out.println("8. Load Saved Timetable");
        System.out.println("9. Exit");
        System.out.println("=".repeat(50));
        System.out.print("Enter your choice (1-9): ");
    }
    
    private int getChoice() {
        try {
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            return choice;
        } catch (Exception e) {
            scanner.nextLine(); // Consume invalid input
            return -1;
        }
    }
    
    private void loadDataFromDatabase() {
        System.out.println("\n--- LOADING DATA FROM DATABASE ---");
        
        try {
            // Load all data from database
            List<Faculty> faculties = dbManager.loadAllFaculty();
            List<Course> courses = dbManager.loadAllCourses();
            List<Room> rooms = dbManager.loadAllRooms();
            List<MeetingLink> meetingLinks = dbManager.loadAllMeetingLinks();
            List<TimeSlot> timeSlots = dbManager.loadAllTimeSlots();
            
            // Clear existing data
            generator = new TimetableGenerator();
            
            // Add loaded data to generator
            for (Course course : courses) {
                generator.addCourse(course);
            }
            
            for (Room room : rooms) {
                generator.addRoom(room);
            }
            
            for (MeetingLink link : meetingLinks) {
                generator.addMeetingLink(link);
            }
            
            for (TimeSlot slot : timeSlots) {
                generator.addTimeSlot(slot);
            }
            
            System.out.println("✅ Data loaded successfully from database:");
            System.out.println("   📚 Courses: " + courses.size());
            System.out.println("   👨‍🏫 Faculty: " + faculties.size());
            System.out.println("   🏢 Rooms: " + rooms.size());
            System.out.println("   🔗 Meeting Links: " + meetingLinks.size());
            System.out.println("   ⏰ Time Slots: " + timeSlots.size());
            
        } catch (Exception e) {
            System.out.println("❌ Error loading data from database: " + e.getMessage());
        }
    }
    
    private void generateTimetable() {
        System.out.println("\n--- GENERATING TIMETABLE ---");
        
        if (generator.getCourses().isEmpty()) {
            System.out.println("No courses available! Please load data from database first.");
            return;
        }
        
        if (generator.getTimeSlots().isEmpty()) {
            System.out.println("No time slots available! Please load data from database first.");
            return;
        }
        
        // Check requirements
        checkRequirements();
        
        boolean success = generator.generateTimetable();
        if (success) {
            System.out.println("✅ Timetable generated successfully!");
            System.out.println("💡 Use option 7 to save the timetable to database.");
        } else {
            System.out.println("❌ Failed to generate timetable!");
        }
    }
    
    private void checkRequirements() {
        System.out.println("\n--- REQUIREMENT CHECK ---");
        
        // Count courses by type
        int onlineCourseCount = 0;
        int offlineCourseCount = 0;
        for (Course course : generator.getCourses()) {
            if (course.isOnline()) {
                onlineCourseCount++;
            } else {
                offlineCourseCount++;
            }
        }
        
        int availableRooms = generator.getRooms().size();
        int availableMeetingLinks = generator.getMeetingLinks().size();
        int totalCourses = generator.getCourses().size();
        int availableTimeSlots = generator.getTimeSlots().size();
        
        System.out.println("📊 CURRENT STATUS:");
        System.out.println("   Total Courses: " + totalCourses);
        System.out.println("   Online Courses: " + onlineCourseCount);
        System.out.println("   Offline Courses: " + offlineCourseCount);
        System.out.println("   Available Rooms: " + availableRooms);
        System.out.println("   Available Meeting Links: " + availableMeetingLinks);
        System.out.println("   Available Time Slots: " + availableTimeSlots);
        
        System.out.println("\n📋 REQUIREMENTS CHECK:");
        
        // Check rooms
        if (offlineCourseCount > 0) {
            if (availableRooms >= offlineCourseCount) {
                System.out.println("✅ Sufficient rooms for offline courses");
            } else {
                System.out.println("❌ Need " + (offlineCourseCount - availableRooms) + " more room(s) for offline courses");
            }
        } else {
            System.out.println("ℹ️  No offline courses - no rooms needed");
        }
        
        // Check meeting links
        if (onlineCourseCount > 0) {
            if (availableMeetingLinks >= onlineCourseCount) {
                System.out.println("✅ Sufficient meeting links for online courses");
            } else {
                System.out.println("❌ Need " + (onlineCourseCount - availableMeetingLinks) + " more meeting link(s) for online courses");
            }
        } else {
            System.out.println("ℹ️  No online courses - no meeting links needed");
        }
        
        // Check time slots
        if (totalCourses > 0) {
            if (availableTimeSlots >= totalCourses) {
                System.out.println("✅ Sufficient time slots for all courses");
            } else {
                System.out.println("❌ Need " + (totalCourses - availableTimeSlots) + " more time slot(s) for all courses");
            }
        } else {
            System.out.println("ℹ️  No courses - no time slots needed");
        }
    }
    
    private void displayTimetable() {
        generator.displayTimetable();
    }
    
    private void displayStatistics() {
        generator.displayStatistics();
    }
    
    private void displayDatabaseStatistics() {
        System.out.println("\n--- DATABASE STATISTICS ---");
        
        Map<String, Integer> stats = dbManager.getDatabaseStatistics();
        
        System.out.println("📊 Database Table Counts:");
        System.out.println("   👨‍🏫 Faculty: " + stats.getOrDefault("faculty", 0));
        System.out.println("   📚 Courses: " + stats.getOrDefault("courses", 0));
        System.out.println("   🏢 Rooms: " + stats.getOrDefault("rooms", 0));
        System.out.println("   🔗 Meeting Links: " + stats.getOrDefault("meeting_links", 0));
        System.out.println("   ⏰ Time Slots: " + stats.getOrDefault("time_slots", 0));
        System.out.println("   📅 Schedule Entries: " + stats.getOrDefault("schedule_entries", 0));
    }
    
    private void showTimeSlotCompatibility() {
        System.out.println("\n--- TIME SLOT COMPATIBILITY ---");
        
        if (generator.getCourses().isEmpty()) {
            System.out.println("No courses loaded!");
            return;
        }
        
        if (generator.getTimeSlots().isEmpty()) {
            System.out.println("No time slots loaded!");
            return;
        }
        
        System.out.println("Course Duration vs Time Slot Duration Matching:");
        System.out.println("=".repeat(60));
        
        for (Course course : generator.getCourses()) {
            System.out.println("\n📚 Course: " + course.getCourseName() + " (" + course.getDuration() + "h)");
            System.out.println("   Compatible time slots:");
            
            boolean hasCompatible = false;
            for (TimeSlot timeSlot : generator.getTimeSlots()) {
                int timeSlotDuration = timeSlot.getEndHour() - timeSlot.getStartHour();
                if (course.getDuration() == timeSlotDuration) {
                    System.out.println("   ✅ " + timeSlot.toString() + " (Duration: " + timeSlotDuration + "h)");
                    hasCompatible = true;
                } else {
                    System.out.println("   ❌ " + timeSlot.toString() + " (Duration: " + timeSlotDuration + "h) - Mismatch!");
                }
            }
            
            if (!hasCompatible) {
                System.out.println("   ⚠️  No compatible time slots found for this course!");
            }
        }
    }
    
    private void saveTimetableToDatabase() {
        System.out.println("\n--- SAVING TIMETABLE TO DATABASE ---");
        
        List<ScheduleEntry> schedule = generator.getSchedule();
        if (schedule.isEmpty()) {
            System.out.println("No timetable to save! Please generate timetable first.");
            return;
        }
        
        boolean success = dbManager.saveTimetable(schedule);
        if (success) {
            System.out.println("✅ Timetable saved to database successfully!");
            System.out.println("📅 " + schedule.size() + " schedule entries saved.");
        } else {
            System.out.println("❌ Failed to save timetable to database!");
        }
    }
    
    private void loadSavedTimetable() {
        System.out.println("\n--- LOADING SAVED TIMETABLE ---");
        
        List<ScheduleEntry> savedSchedule = dbManager.loadSavedTimetable();
        if (savedSchedule.isEmpty()) {
            System.out.println("No saved timetable found in database!");
            return;
        }
        
        System.out.println("✅ Loaded " + savedSchedule.size() + " schedule entries from database.");
        
        // Display the loaded timetable
        System.out.println("\n--- LOADED TIMETABLE ---");
        System.out.printf("%-15s | %-20s | %-15s | %-10s | %s%n", 
            "Course ID", "Course Name", "Faculty", "Location", "Time Slot");
        System.out.println("-".repeat(100));
        
        for (ScheduleEntry entry : savedSchedule) {
            String locationStr = entry.getLocation() instanceof Room ? 
                ((Room) entry.getLocation()).getRoomId() : 
                ((MeetingLink) entry.getLocation()).getLinkId();
                
            System.out.printf("%-15s | %-20s | %-15s | %-10s | %s%n",
                entry.getCourse().getCourseId(),
                entry.getCourse().getCourseName(),
                entry.getCourse().getFaculty().getName(),
                locationStr,
                entry.getTimeSlot().toString()
            );
        }
    }
}
