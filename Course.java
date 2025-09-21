public class Course {
    private String courseId;
    private String courseName;
    private int duration;
    private Faculty faculty;
    private boolean isOnline;
    
    public Course(String courseId, String courseName, int duration, Faculty faculty, boolean isOnline) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.duration = duration;
        this.faculty = faculty;
        this.isOnline = isOnline;
    }
    
    // Getters
    public String getCourseId() {
        return courseId;
    }
    
    public String getCourseName() {
        return courseName;
    }
    
    public int getDuration() {
        return duration;
    }
    
    public Faculty getFaculty() {
        return faculty;
    }
    
    public boolean isOnline() {
        return isOnline;
    }
    
    // Setters
    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }
    
    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }
    
    public void setDuration(int duration) {
        this.duration = duration;
    }
    
    public void setFaculty(Faculty faculty) {
        this.faculty = faculty;
    }
    
    public void setOnline(boolean isOnline) {
        this.isOnline = isOnline;
    }
    
    @Override
    public String toString() {
        return "Course{ID: " + courseId + ", Name: " + courseName + ", Duration: " + duration + "h, Faculty: " + faculty.getName() + ", Online: " + isOnline + "}";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Course course = (Course) obj;
        return courseId != null ? courseId.equals(course.courseId) : course.courseId == null;
    }
    
    @Override
    public int hashCode() {
        return courseId != null ? courseId.hashCode() : 0;
    }
}
