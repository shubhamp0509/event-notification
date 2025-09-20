package com.example.eventnotificationsystem.service;

import com.example.eventnotificationsystem.model.Event;
import com.example.eventnotificationsystem.model.EventRequest;
import com.example.eventnotificationsystem.model.EventResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class EventService {
    
    private static final Logger logger = LoggerFactory.getLogger(EventService.class);
    
    @Autowired
    private EventQueueService eventQueueService;
    
    public EventResponse createEvent(EventRequest eventRequest) {
        String eventId = generateEventId();
        
        Event event = new Event(
                eventId,
                eventRequest.getEventType(),
                eventRequest.getPayload(),
                eventRequest.getCallbackUrl()
        );
        
        try {
            eventQueueService.addEvent(event);
            logger.info("Event {} added to queue for processing", eventId);
            
            return new EventResponse(eventId, "Event accepted for processing.");
            
        } catch (IllegalStateException e) {
            logger.warn("Cannot accept event {} - system is shutting down", eventId);
            throw e;
        } catch (Exception e) {
            logger.error("Error adding event {} to queue", eventId, e);
            throw new RuntimeException("Failed to process event", e);
        }
    }
    
    private String generateEventId() {
        return "e" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }
}
