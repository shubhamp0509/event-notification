package com.example.eventnotificationsystem.controller;

import com.example.eventnotificationsystem.model.EventRequest;
import com.example.eventnotificationsystem.model.EventResponse;
import com.example.eventnotificationsystem.service.EventService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "*")
public class EventController {
    
    private static final Logger logger = LoggerFactory.getLogger(EventController.class);
    
    @Autowired
    private EventService eventService;
    
    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody EventRequest eventRequest) {
        try {
            logger.info("Received event request: {}", eventRequest.getEventType());
            
            EventResponse response = eventService.createEvent(eventRequest);
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalStateException e) {
            logger.warn("System is shutting down, rejecting new events");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new EventResponse(null, "System is shutting down, cannot accept new events"));
                    
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid event request: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new EventResponse(null, "Invalid request: " + e.getMessage()));
                    
        } catch (Exception e) {
            logger.error("Error processing event request", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new EventResponse(null, "Internal server error"));
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Event Notification System is running");
    }
}
