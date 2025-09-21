public class MeetingLink {
    private String linkId;
    private String url;
    
    public MeetingLink(String linkId, String url) {
        this.linkId = linkId;
        this.url = url;
    }
    
    // Getters
    public String getLinkId() {
        return linkId;
    }
    
    public String getUrl() {
        return url;
    }
    
    // Setters
    public void setLinkId(String linkId) {
        this.linkId = linkId;
    }
    
    public void setUrl(String url) {
        this.url = url;
    }
    
    @Override
    public String toString() {
        return "MeetingLink{ID: " + linkId + ", URL: " + url + "}";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        MeetingLink link = (MeetingLink) obj;
        return linkId != null ? linkId.equals(link.linkId) : link.linkId == null;
    }
    
    @Override
    public int hashCode() {
        return linkId != null ? linkId.hashCode() : 0;
    }
}
