package com.example.eventnotificationsystem.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

public class EventRequest {
    
    @NotNull(message = "Event type is required")
    private EventType eventType;
    
    @NotNull(message = "Payload is required")
    private Map<String, Object> payload;
    
    @NotBlank(message = "Callback URL is required")
    @JsonProperty("callbackUrl")
    private String callbackUrl;
    
    // Constructors
    public EventRequest() {}
    
    public EventRequest(EventType eventType, Map<String, Object> payload, String callbackUrl) {
        this.eventType = eventType;
        this.payload = payload;
        this.callbackUrl = callbackUrl;
    }
    
    // Getters and Setters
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
}
