package com.example.eventnotificationsystem.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Map;

public class Event {
    
    @NotBlank(message = "Event ID is required")
    private String eventId;
    
    @NotNull(message = "Event type is required")
    private EventType eventType;
    
    @NotNull(message = "Payload is required")
    private Map<String, Object> payload;
    
    @NotBlank(message = "Callback URL is required")
    @JsonProperty("callbackUrl")
    private String callbackUrl;
    
    private EventStatus status = EventStatus.PENDING;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime processedAt;
    private String errorMessage;
    
    // Constructors
    public Event() {}
    
    public Event(String eventId, EventType eventType, Map<String, Object> payload, String callbackUrl) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.payload = payload;
        this.callbackUrl = callbackUrl;
    }
    
    // Getters and Setters
    public String getEventId() {
        return eventId;
    }
    
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
    
    public EventType getEventType() {
        return eventType;
    }
    
    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }
    
    public Map<String, Object> getPayload() {
        return payload;
    }
    
    public void setPayload(Map<String, Object> payload) {
        this.payload = payload;
    }
    
    public String getCallbackUrl() {
        return callbackUrl;
    }
    
    public void setCallbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
    }
    
    public EventStatus getStatus() {
        return status;
    }
    
    public void setStatus(EventStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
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
