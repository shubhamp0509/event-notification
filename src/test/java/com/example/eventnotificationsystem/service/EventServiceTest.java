package com.example.eventnotificationsystem.service;

import com.example.eventnotificationsystem.model.EventRequest;
import com.example.eventnotificationsystem.model.EventResponse;
import com.example.eventnotificationsystem.model.EventType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventQueueService eventQueueService;

    @InjectMocks
    private EventService eventService;

    private EventRequest eventRequest;

    @BeforeEach
    void setUp() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("recipient", "test@example.com");
        payload.put("message", "Test message");

        eventRequest = new EventRequest();
        eventRequest.setEventType(EventType.EMAIL);
        eventRequest.setPayload(payload);
        eventRequest.setCallbackUrl("http://example.com/callback");
    }

    @Test
    void testCreateEvent_Success() {
        // Given
        doNothing().when(eventQueueService).addEvent(any());

        // When
        EventResponse response = eventService.createEvent(eventRequest);

        // Then
        assertNotNull(response);
        assertNotNull(response.getEventId());
        assertTrue(response.getEventId().startsWith("e"));
        assertEquals("Event accepted for processing.", response.getMessage());
        verify(eventQueueService).addEvent(any());
    }

    @Test
    void testCreateEvent_SystemShuttingDown() {
        // Given
        doThrow(new IllegalStateException("System is shutting down"))
                .when(eventQueueService).addEvent(any());

        // When & Then
        assertThrows(IllegalStateException.class, () -> {
            eventService.createEvent(eventRequest);
        });
    }

    @Test
    void testCreateEvent_GeneralException() {
        // Given
        doThrow(new RuntimeException("Queue error"))
                .when(eventQueueService).addEvent(any());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            eventService.createEvent(eventRequest);
        });
    }

    @Test
    void testEventIdGeneration() {
        // Given
        doNothing().when(eventQueueService).addEvent(any());

        // When
        EventResponse response1 = eventService.createEvent(eventRequest);
        EventResponse response2 = eventService.createEvent(eventRequest);

        // Then
        assertNotEquals(response1.getEventId(), response2.getEventId());
        assertTrue(response1.getEventId().startsWith("e"));
        assertTrue(response2.getEventId().startsWith("e"));
    }
}
