public class ScheduleEntry {
    private Course course;
    private Object location; // Can be Room or MeetingLink
    private TimeSlot timeSlot;
    
    public ScheduleEntry(Course course, Object location, TimeSlot timeSlot) {
        this.course = course;
        this.location = location;
        this.timeSlot = timeSlot;
    }
    
    // Getters
    public Course getCourse() {
        return course;
    }
    
    public Object getLocation() {
        return location;
    }
    
    public TimeSlot getTimeSlot() {
        return timeSlot;
    }
    
    // Setters
    public void setCourse(Course course) {
        this.course = course;
    }
    
    public void setLocation(Object location) {
        this.location = location;
    }
    
    public void setTimeSlot(TimeSlot timeSlot) {
        this.timeSlot = timeSlot;
    }
    
    public boolean conflictsWith(ScheduleEntry other) {
        if (other == null) return false;
        
        // Check if same faculty
        if (this.course.getFaculty().equals(other.course.getFaculty())) {
            return true;
        }
        
        // Check if same time slot
        if (this.timeSlot.conflictsWith(other.timeSlot)) {
            return true;
        }
        
        // Check if same location
        if (this.location.equals(other.location)) {
            return true;
        }
        
        return false;
    }
    
    @Override
    public String toString() {
        String locationStr = location instanceof Room ? 
            ((Room) location).getRoomId() : 
            ((MeetingLink) location).getLinkId();
            
        return "ScheduleEntry{Course: " + course.getCourseName() + 
               ", Location: " + locationStr + 
               ", Time: " + timeSlot.toString() + "}";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ScheduleEntry entry = (ScheduleEntry) obj;
        return course != null ? course.equals(entry.course) : entry.course == null;
    }
    
    @Override
    public int hashCode() {
        return course != null ? course.hashCode() : 0;
    }
}
