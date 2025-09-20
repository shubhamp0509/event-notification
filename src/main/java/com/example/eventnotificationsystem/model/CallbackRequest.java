package com.example.eventnotificationsystem.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public class CallbackRequest {
    
    @JsonProperty("eventId")
    private String eventId;
    
    private EventStatus status;
    
    @JsonProperty("eventType")
    private EventType eventType;
    
    @JsonProperty("processedAt")
    private LocalDateTime processedAt;
    
    private String errorMessage;
    
    // Constructors
    public CallbackRequest() {}
    
    public CallbackRequest(String eventId, EventStatus status, EventType eventType, LocalDateTime processedAt) {
        this.eventId = eventId;
        this.status = status;
        this.eventType = eventType;
        this.processedAt = processedAt;
    }
    
    public CallbackRequest(String eventId, EventStatus status, EventType eventType, LocalDateTime processedAt, String errorMessage) {
        this.eventId = eventId;
        this.status = status;
        this.eventType = eventType;
        this.processedAt = processedAt;
        this.errorMessage = errorMessage;
    }
    
    // Getters and Setters
    public String getEventId() {
        return eventId;
    }
    
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
    
    public EventStatus getStatus() {
        return status;
    }
    
    public void setStatus(EventStatus status) {
        this.status = status;
    }
    
    public EventType getEventType() {
        return eventType;
    }
    
    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }
    
    public LocalDateTime getProcessedAt() {
        return processedAt;
    }
    
    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
