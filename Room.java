public class Room {
    private String roomId;
    private int capacity;
    
    public Room(String roomId, int capacity) {
        this.roomId = roomId;
        this.capacity = capacity;
    }
    
    // Getters
    public String getRoomId() {
        return roomId;
    }
    
    public int getCapacity() {
        return capacity;
    }
    
    // Setters
    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }
    
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
    
    @Override
    public String toString() {
        return "Room{ID: " + roomId + ", Capacity: " + capacity + "}";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Room room = (Room) obj;
        return roomId != null ? roomId.equals(room.roomId) : room.roomId == null;
    }
    
    @Override
    public int hashCode() {
        return roomId != null ? roomId.hashCode() : 0;
    }
}
