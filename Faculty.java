public class Faculty {
    private String facultyId;
    private String name;
    
    public Faculty(String facultyId, String name) {
        this.facultyId = facultyId;
        this.name = name;
    }
    
    // Getters
    public String getFacultyId() {
        return facultyId;
    }
    
    public String getName() {
        return name;
    }
    
    // Setters
    public void setFacultyId(String facultyId) {
        this.facultyId = facultyId;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    @Override
    public String toString() {
        return "Faculty{ID: " + facultyId + ", Name: " + name + "}";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Faculty faculty = (Faculty) obj;
        return facultyId != null ? facultyId.equals(faculty.facultyId) : faculty.facultyId == null;
    }
    
    @Override
    public int hashCode() {
        return facultyId != null ? facultyId.hashCode() : 0;
    }
}
