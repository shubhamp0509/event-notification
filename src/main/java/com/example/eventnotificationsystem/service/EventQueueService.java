package com.example.eventnotificationsystem.service;

import com.example.eventnotificationsystem.model.Event;
import com.example.eventnotificationsystem.model.EventType;
import org.springframework.stereotype.Service;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class EventQueueService {
    
    private final BlockingQueue<Event> emailQueue = new LinkedBlockingQueue<>();
    private final BlockingQueue<Event> smsQueue = new LinkedBlockingQueue<>();
    private final BlockingQueue<Event> pushQueue = new LinkedBlockingQueue<>();
    
    private final AtomicBoolean isShuttingDown = new AtomicBoolean(false);
    
    public void addEvent(Event event) {
        if (isShuttingDown.get()) {
            throw new IllegalStateException("System is shutting down, cannot accept new events");
        }
        
        switch (event.getEventType()) {
            case EMAIL:
                emailQueue.offer(event);
                break;
            case SMS:
                smsQueue.offer(event);
                break;
            case PUSH:
                pushQueue.offer(event);
                break;
            default:
                throw new IllegalArgumentException("Unknown event type: " + event.getEventType());
        }
    }
    
    public Event takeEvent(EventType eventType) throws InterruptedException {
        switch (eventType) {
            case EMAIL:
                return emailQueue.take();
            case SMS:
                return smsQueue.take();
            case PUSH:
                return pushQueue.take();
            default:
                throw new IllegalArgumentException("Unknown event type: " + eventType);
        }
    }
    
    public boolean isEmpty(EventType eventType) {
        switch (eventType) {
            case EMAIL:
                return emailQueue.isEmpty();
            case SMS:
                return smsQueue.isEmpty();
            case PUSH:
                return pushQueue.isEmpty();
            default:
                return true;
        }
    }
    
    public int getQueueSize(EventType eventType) {
        switch (eventType) {
            case EMAIL:
                return emailQueue.size();
            case SMS:
                return smsQueue.size();
            case PUSH:
                return pushQueue.size();
            default:
                return 0;
        }
    }
    
    public void setShuttingDown(boolean shuttingDown) {
        this.isShuttingDown.set(shuttingDown);
    }
    
    public boolean isShuttingDown() {
        return isShuttingDown.get();
    }
    
    public boolean areAllQueuesEmpty() {
        return emailQueue.isEmpty() && smsQueue.isEmpty() && pushQueue.isEmpty();
    }
}
