import java.util.*;

public class TimetableGenerator {
    private final List<Course> courses;
    private final List<Room> rooms;
    private final List<MeetingLink> meetingLinks;
    private final List<TimeSlot> timeSlots;
    private final List<ScheduleEntry> schedule;
    
    public TimetableGenerator() {
        this.courses = new ArrayList<>();
        this.rooms = new ArrayList<>();
        this.meetingLinks = new ArrayList<>();
        this.timeSlots = new ArrayList<>();
        this.schedule = new ArrayList<>();
    }
    
    // Add methods
    public void addCourse(Course course) {
        courses.add(course);
    }
    
    public void addRoom(Room room) {
        rooms.add(room);
    }
    
    public void addMeetingLink(MeetingLink meetingLink) {
        meetingLinks.add(meetingLink);
    }
    
    public void addTimeSlot(TimeSlot timeSlot) {
        timeSlots.add(timeSlot);
    }
    
    // Get methods
    public List<Course> getCourses() {
        return new ArrayList<>(courses);
    }
    
    public List<Room> getRooms() {
        return new ArrayList<>(rooms);
    }
    
    public List<MeetingLink> getMeetingLinks() {
        return new ArrayList<>(meetingLinks);
    }
    
    public List<TimeSlot> getTimeSlots() {
        return new ArrayList<>(timeSlots);
    }
    
    public List<ScheduleEntry> getSchedule() {
        return new ArrayList<>(schedule);
    }
    
    public boolean generateTimetable() {
        System.out.println("Starting timetable generation...");
        
        // Clear existing schedule
        schedule.clear();
        
        // Sort courses by duration (longer courses first for better scheduling)
        List<Course> sortedCourses = new ArrayList<>(courses);
        sortedCourses.sort((c1, c2) -> Integer.compare(c2.getDuration(), c1.getDuration()));
        
        System.out.println("Scheduling " + sortedCourses.size() + " courses...");
        
        for (Course course : sortedCourses) {
            System.out.println("Scheduling course: " + course.getCourseName());
            
            // Find compatible time slot
            TimeSlot compatibleTimeSlot = findCompatibleTimeSlot(course);
            if (compatibleTimeSlot == null) {
                System.out.println("❌ No compatible time slot found for: " + course.getCourseName());
                continue;
            }
            
            // Find available location
            Object location = findAvailableLocation(course, compatibleTimeSlot);
            if (location == null) {
                System.out.println("❌ No available location for: " + course.getCourseName());
                continue;
            }
            
            // Create schedule entry
            ScheduleEntry entry = new ScheduleEntry(course, location, compatibleTimeSlot);
            schedule.add(entry);
            
            System.out.println("✅ Scheduled: " + course.getCourseName() + 
                             " at " + (location instanceof Room ? ((Room) location).getRoomId() : ((MeetingLink) location).getLinkId()) +
                             " on " + compatibleTimeSlot.toString());
        }
        
        System.out.println("Timetable generation completed. Scheduled " + schedule.size() + " out of " + courses.size() + " courses.");
        return !schedule.isEmpty();
    }
    
    private TimeSlot findCompatibleTimeSlot(Course course) {
        for (TimeSlot timeSlot : timeSlots) {
            if (canScheduleCourse(course, timeSlot)) {
                return timeSlot;
            }
        }
        return null;
    }
    
    private boolean canScheduleCourse(Course course, TimeSlot timeSlot) {
        // Check if time slot duration matches course duration
        int timeSlotDuration = timeSlot.getEndHour() - timeSlot.getStartHour();
        if (course.getDuration() != timeSlotDuration) {
            return false;
        }
        
        // Check for conflicts with existing schedule entries
        for (ScheduleEntry entry : schedule) {
            // Check faculty conflict
            if (entry.getCourse().getFaculty().equals(course.getFaculty())) {
                if (entry.getTimeSlot().conflictsWith(timeSlot)) {
                    return false;
                }
            }
            
            // Check time slot conflict
            if (entry.getTimeSlot().conflictsWith(timeSlot)) {
                return false;
            }
        }
        
        return true;
    }
    
    private Object findAvailableLocation(Course course, TimeSlot timeSlot) {
        if (course.isOnline()) {
            return findAvailableMeetingLink(timeSlot);
        } else {
            return findAvailableRoom(timeSlot);
        }
    }
    
    private Room findAvailableRoom(TimeSlot timeSlot) {
        // First try to find a room that hasn't been used yet
        for (Room room : rooms) {
            boolean roomUsed = false;
            for (ScheduleEntry entry : schedule) {
                if (entry.getLocation() instanceof Room && entry.getLocation().equals(room)) {
                    if (entry.getTimeSlot().conflictsWith(timeSlot)) {
                        roomUsed = true;
                        break;
                    }
                }
            }
            if (!roomUsed) {
                return room;
            }
        }
        
        // If all rooms have been used, find any available room
        for (Room room : rooms) {
            boolean available = true;
            for (ScheduleEntry entry : schedule) {
                if (entry.getLocation() instanceof Room && entry.getLocation().equals(room)) {
                    if (entry.getTimeSlot().conflictsWith(timeSlot)) {
                        available = false;
                        break;
                    }
                }
            }
            if (available) {
                return room;
            }
        }
        
        return null;
    }
    
    private MeetingLink findAvailableMeetingLink(TimeSlot timeSlot) {
        // First try to find a meeting link that hasn't been used yet
        for (MeetingLink link : meetingLinks) {
            boolean linkUsed = false;
            for (ScheduleEntry entry : schedule) {
                if (entry.getLocation() instanceof MeetingLink && entry.getLocation().equals(link)) {
                    if (entry.getTimeSlot().conflictsWith(timeSlot)) {
                        linkUsed = true;
                        break;
                    }
                }
            }
            if (!linkUsed) {
                return link;
            }
        }
        
        // If all meeting links have been used, find any available meeting link
        for (MeetingLink link : meetingLinks) {
            boolean available = true;
            for (ScheduleEntry entry : schedule) {
                if (entry.getLocation() instanceof MeetingLink && entry.getLocation().equals(link)) {
                    if (entry.getTimeSlot().conflictsWith(timeSlot)) {
                        available = false;
                        break;
                    }
                }
            }
            if (available) {
                return link;
            }
        }
        
        return null;
    }
    
    public void displayTimetable() {
        if (schedule.isEmpty()) {
            System.out.println("No timetable generated yet!");
            return;
        }
        
        System.out.println("\n" + "=".repeat(100));
        System.out.println("                           SMART TIMETABLE");
        System.out.println("=".repeat(100));
        System.out.printf("%-15s | %-20s | %-15s | %-10s | %s%n", 
            "Course ID", "Course Name", "Faculty", "Location", "Time Slot");
        System.out.println("-".repeat(100));
        
        for (ScheduleEntry entry : schedule) {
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
        
        System.out.println("=".repeat(100));
        System.out.println("Total scheduled courses: " + schedule.size());
    }
    
    public void displayStatistics() {
        System.out.println("\n--- TIMETABLE STATISTICS ---");
        System.out.println("📊 Course Distribution:");
        
        int onlineCount = 0;
        int offlineCount = 0;
        Map<String, Integer> facultyWorkload = new HashMap<>();
        
        for (ScheduleEntry entry : schedule) {
            if (entry.getCourse().isOnline()) {
                onlineCount++;
            } else {
                offlineCount++;
            }
            
            String facultyName = entry.getCourse().getFaculty().getName();
            facultyWorkload.put(facultyName, facultyWorkload.getOrDefault(facultyName, 0) + 1);
        }
        
        System.out.println("   Online Courses: " + onlineCount);
        System.out.println("   Offline Courses: " + offlineCount);
        System.out.println("   Total Scheduled: " + schedule.size());
        
        System.out.println("\n👨‍🏫 Faculty Workload:");
        for (Map.Entry<String, Integer> entry : facultyWorkload.entrySet()) {
            System.out.println("   " + entry.getKey() + ": " + entry.getValue() + " course(s)");
        }
        
        System.out.println("\n🏢 Room Usage:");
        Map<String, Integer> roomUsage = new HashMap<>();
        for (ScheduleEntry entry : schedule) {
            if (entry.getLocation() instanceof Room) {
                String roomId = ((Room) entry.getLocation()).getRoomId();
                roomUsage.put(roomId, roomUsage.getOrDefault(roomId, 0) + 1);
            }
        }
        
        for (Map.Entry<String, Integer> entry : roomUsage.entrySet()) {
            System.out.println("   " + entry.getKey() + ": " + entry.getValue() + " course(s)");
        }
        
        System.out.println("\n🔗 Meeting Link Usage:");
        Map<String, Integer> linkUsage = new HashMap<>();
        for (ScheduleEntry entry : schedule) {
            if (entry.getLocation() instanceof MeetingLink) {
                String linkId = ((MeetingLink) entry.getLocation()).getLinkId();
                linkUsage.put(linkId, linkUsage.getOrDefault(linkId, 0) + 1);
            }
        }
        
        for (Map.Entry<String, Integer> entry : linkUsage.entrySet()) {
            System.out.println("   " + entry.getKey() + ": " + entry.getValue() + " course(s)");
        }
    }
}
