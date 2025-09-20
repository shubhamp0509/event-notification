package com.example.eventnotificationsystem.model;

public class EventResponse {
    
    private String eventId;
    private String message;
    
    // Constructors
    public EventResponse() {}
    
    public EventResponse(String eventId, String message) {
        this.eventId = eventId;
        this.message = message;
    }
    
    // Getters and Setters
    public String getEventId() {
        return eventId;
    }
    
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}
