public class TimeSlot {
    private String day;
    private int startHour;
    private int endHour;
    
    public TimeSlot(String day, int startHour, int endHour) {
        this.day = day;
        this.startHour = startHour;
        this.endHour = endHour;
    }
    
    // Getters
    public String getDay() {
        return day;
    }
    
    public int getStartHour() {
        return startHour;
    }
    
    public int getEndHour() {
        return endHour;
    }
    
    // Setters
    public void setDay(String day) {
        this.day = day;
    }
    
    public void setStartHour(int startHour) {
        this.startHour = startHour;
    }
    
    public void setEndHour(int endHour) {
        this.endHour = endHour;
    }
    
    public boolean conflictsWith(TimeSlot other) {
        if (other == null) return false;
        return this.day.equals(other.day) && 
               this.startHour < other.endHour && 
               this.endHour > other.startHour;
    }
    
    @Override
    public String toString() {
        return day + " " + String.format("%02d:00-%02d:00", startHour, endHour);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        TimeSlot timeSlot = (TimeSlot) obj;
        return startHour == timeSlot.startHour &&
               endHour == timeSlot.endHour &&
               day != null ? day.equals(timeSlot.day) : timeSlot.day == null;
    }
    
    @Override
    public int hashCode() {
        int result = day != null ? day.hashCode() : 0;
        result = 31 * result + startHour;
        result = 31 * result + endHour;
        return result;
    }
}
