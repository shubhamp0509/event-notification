package com.example.eventnotificationsystem.service;

import com.example.eventnotificationsystem.model.Event;
import com.example.eventnotificationsystem.model.EventType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EventQueueServiceTest {

    private EventQueueService eventQueueService;

    @BeforeEach
    void setUp() {
        eventQueueService = new EventQueueService();
    }

    @Test
    void testAddEvent_Email() {
        // Given
        Event event = createEvent(EventType.EMAIL);

        // When
        eventQueueService.addEvent(event);

        // Then
        assertFalse(eventQueueService.isEmpty(EventType.EMAIL));
        assertEquals(1, eventQueueService.getQueueSize(EventType.EMAIL));
    }

    @Test
    void testAddEvent_Sms() {
        // Given
        Event event = createEvent(EventType.SMS);

        // When
        eventQueueService.addEvent(event);

        // Then
        assertFalse(eventQueueService.isEmpty(EventType.SMS));
        assertEquals(1, eventQueueService.getQueueSize(EventType.SMS));
    }

    @Test
    void testAddEvent_Push() {
        // Given
        Event event = createEvent(EventType.PUSH);

        // When
        eventQueueService.addEvent(event);

        // Then
        assertFalse(eventQueueService.isEmpty(EventType.PUSH));
        assertEquals(1, eventQueueService.getQueueSize(EventType.PUSH));
    }

    @Test
    void testTakeEvent_Email() throws InterruptedException {
        // Given
        Event event = createEvent(EventType.EMAIL);
        eventQueueService.addEvent(event);

        // When
        Event takenEvent = eventQueueService.takeEvent(EventType.EMAIL);

        // Then
        assertEquals(event, takenEvent);
        assertTrue(eventQueueService.isEmpty(EventType.EMAIL));
    }

    @Test
    void testTakeEvent_Sms() throws InterruptedException {
        // Given
        Event event = createEvent(EventType.SMS);
        eventQueueService.addEvent(event);

        // When
        Event takenEvent = eventQueueService.takeEvent(EventType.SMS);

        // Then
        assertEquals(event, takenEvent);
        assertTrue(eventQueueService.isEmpty(EventType.SMS));
    }

    @Test
    void testTakeEvent_Push() throws InterruptedException {
        // Given
        Event event = createEvent(EventType.PUSH);
        eventQueueService.addEvent(event);

        // When
        Event takenEvent = eventQueueService.takeEvent(EventType.PUSH);

        // Then
        assertEquals(event, takenEvent);
        assertTrue(eventQueueService.isEmpty(EventType.PUSH));
    }

    @Test
    void testShuttingDown() {
        // Given
        Event event = createEvent(EventType.EMAIL);

        // When
        eventQueueService.setShuttingDown(true);

        // Then
        assertTrue(eventQueueService.isShuttingDown());
        assertThrows(IllegalStateException.class, () -> {
            eventQueueService.addEvent(event);
        });
    }

    @Test
    void testAreAllQueuesEmpty() {
        // Given & When
        boolean allEmpty = eventQueueService.areAllQueuesEmpty();

        // Then
        assertTrue(allEmpty);
    }

    @Test
    void testAreAllQueuesEmpty_WithEvents() {
        // Given
        eventQueueService.addEvent(createEvent(EventType.EMAIL));

        // When
        boolean allEmpty = eventQueueService.areAllQueuesEmpty();

        // Then
        assertFalse(allEmpty);
    }

    private Event createEvent(EventType eventType) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("test", "value");

        return new Event("test-id", eventType, payload, "http://example.com/callback");
    }
}
