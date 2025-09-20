package com.example.eventnotificationsystem.controller;

import com.example.eventnotificationsystem.model.EventRequest;
import com.example.eventnotificationsystem.model.EventResponse;
import com.example.eventnotificationsystem.model.EventType;
import com.example.eventnotificationsystem.service.EventService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventService eventService;

    @Autowired
    private ObjectMapper objectMapper;

    private EventRequest validEventRequest;

    @BeforeEach
    void setUp() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("recipient", "test@example.com");
        payload.put("message", "Test message");

        validEventRequest = new EventRequest();
        validEventRequest.setEventType(EventType.EMAIL);
        validEventRequest.setPayload(payload);
        validEventRequest.setCallbackUrl("http://example.com/callback");
    }

    @Test
    void testCreateEvent_Success() throws Exception {
        // Given
        EventResponse response = new EventResponse("e12345678", "Event accepted for processing.");
        when(eventService.createEvent(any(EventRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validEventRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventId").value("e12345678"))
                .andExpect(jsonPath("$.message").value("Event accepted for processing."));
    }

    @Test
    void testCreateEvent_SystemShuttingDown() throws Exception {
        // Given
        when(eventService.createEvent(any(EventRequest.class)))
                .thenThrow(new IllegalStateException("System is shutting down"));

        // When & Then
        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validEventRequest)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("System is shutting down, cannot accept new events"));
    }

    @Test
    void testCreateEvent_InvalidRequest() throws Exception {
        // Given
        when(eventService.createEvent(any(EventRequest.class)))
                .thenThrow(new IllegalArgumentException("Invalid event type"));

        // When & Then
        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validEventRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request: Invalid event type"));
    }

    @Test
    void testCreateEvent_InternalServerError() throws Exception {
        // Given
        when(eventService.createEvent(any(EventRequest.class)))
                .thenThrow(new RuntimeException("Internal error"));

        // When & Then
        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validEventRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Internal server error"));
    }

    @Test
    void testCreateEvent_MissingEventType() throws Exception {
        // Given
        Map<String, Object> payload = new HashMap<>();
        payload.put("recipient", "test@example.com");
        payload.put("message", "Test message");

        EventRequest invalidRequest = new EventRequest();
        invalidRequest.setPayload(payload);
        invalidRequest.setCallbackUrl("http://example.com/callback");
        // eventType is null

        // When & Then
        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateEvent_MissingPayload() throws Exception {
        // Given
        EventRequest invalidRequest = new EventRequest();
        invalidRequest.setEventType(EventType.EMAIL);
        invalidRequest.setCallbackUrl("http://example.com/callback");
        // payload is null

        // When & Then
        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateEvent_MissingCallbackUrl() throws Exception {
        // Given
        Map<String, Object> payload = new HashMap<>();
        payload.put("recipient", "test@example.com");
        payload.put("message", "Test message");

        EventRequest invalidRequest = new EventRequest();
        invalidRequest.setEventType(EventType.EMAIL);
        invalidRequest.setPayload(payload);
        // callbackUrl is null

        // When & Then
        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/api/events/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Event Notification System is running"));
    }
}
