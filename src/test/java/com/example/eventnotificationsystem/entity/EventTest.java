package com.example.eventnotificationsystem.entity;

import com.example.eventnotificationsystem.model.Event;
import com.example.eventnotificationsystem.model.EventType;
import com.example.eventnotificationsystem.model.EventStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class EventTest {

    private Event event;

    @BeforeEach
    void setUp() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("recipient", "test@example.com");
        payload.put("message", "Test message");
        
        event = new Event();
        event.setEventId("test-123");
        event.setEventType(EventType.EMAIL);
        event.setPayload(payload);
        event.setCallbackUrl("http://example.com/callback");
        event.setStatus(EventStatus.PENDING);
    }

    @Test
    void testEventCreation() {
        assertNotNull(event);
        assertEquals("test-123", event.getEventId());
        assertEquals(EventType.EMAIL, event.getEventType());
        assertEquals(EventStatus.PENDING, event.getStatus());
        assertEquals("http://example.com/callback", event.getCallbackUrl());
    }

    @Test
    void testEventWithConstructor() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("recipient", "user@example.com");
        payload.put("message", "Test message");
        
        Event newEvent = new Event("e123", EventType.SMS, payload, "http://test.com/callback");
        
        assertEquals("e123", newEvent.getEventId());
        assertEquals(EventType.SMS, newEvent.getEventType());
        assertEquals(payload, newEvent.getPayload());
        assertEquals("http://test.com/callback", newEvent.getCallbackUrl());
    }

    @Test
    void testEventTypeEnum() {
        assertEquals(3, EventType.values().length);
        assertTrue(EventType.EMAIL.name().equals("EMAIL"));
        assertTrue(EventType.SMS.name().equals("SMS"));
        assertTrue(EventType.PUSH.name().equals("PUSH"));
    }

    @Test
    void testEventStatusEnum() {
        assertEquals(4, EventStatus.values().length);
        assertTrue(EventStatus.PENDING.name().equals("PENDING"));
        assertTrue(EventStatus.PROCESSING.name().equals("PROCESSING"));
        assertTrue(EventStatus.COMPLETED.name().equals("COMPLETED"));
        assertTrue(EventStatus.FAILED.name().equals("FAILED"));
    }

    @Test
    void testEventSettersAndGetters() {
        event.setEventId("new-id");
        event.setEventType(EventType.PUSH);
        event.setStatus(EventStatus.COMPLETED);
        event.setErrorMessage("Test error");
        
        assertEquals("new-id", event.getEventId());
        assertEquals(EventType.PUSH, event.getEventType());
        assertEquals(EventStatus.COMPLETED, event.getStatus());
        assertEquals("Test error", event.getErrorMessage());
    }
}
