package com.example.eventnotificationsystem.service;

import com.example.eventnotificationsystem.model.Event;
import com.example.eventnotificationsystem.model.EventStatus;
import com.example.eventnotificationsystem.model.EventType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Service
public class EventProcessorService {
    
    private static final Logger logger = LoggerFactory.getLogger(EventProcessorService.class);
    
    @Autowired
    private EventQueueService eventQueueService;
    
    @Autowired
    private CallbackService callbackService;
    
    private final ExecutorService emailExecutor = Executors.newSingleThreadExecutor(r -> new Thread(r, "email-processor"));
    private final ExecutorService smsExecutor = Executors.newSingleThreadExecutor(r -> new Thread(r, "sms-processor"));
    private final ExecutorService pushExecutor = Executors.newSingleThreadExecutor(r -> new Thread(r, "push-processor"));
    
    private final Random random = new Random();
    private final double FAILURE_RATE = 0.1; // 10% failure rate
    
    public void startProcessing() {
        logger.info("Starting event processors...");
        
        // Start email processor
        emailExecutor.submit(this::processEmailEvents);
        
        // Start SMS processor
        smsExecutor.submit(this::processSmsEvents);
        
        // Start push processor
        pushExecutor.submit(this::processPushEvents);
        
        logger.info("All event processors started");
    }
    
    private void processEmailEvents() {
        logger.info("Email processor started");
        while (!Thread.currentThread().isInterrupted() && !eventQueueService.isShuttingDown()) {
            try {
                if (!eventQueueService.isEmpty(EventType.EMAIL)) {
                    Event event = eventQueueService.takeEvent(EventType.EMAIL);
                    processEvent(event, 5000); // 5 seconds for email
                } else {
                    Thread.sleep(100); // Small delay when queue is empty
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                logger.error("Error processing email event", e);
            }
        }
        logger.info("Email processor stopped");
    }
    
    private void processSmsEvents() {
        logger.info("SMS processor started");
        while (!Thread.currentThread().isInterrupted() && !eventQueueService.isShuttingDown()) {
            try {
                if (!eventQueueService.isEmpty(EventType.SMS)) {
                    Event event = eventQueueService.takeEvent(EventType.SMS);
                    processEvent(event, 3000); // 3 seconds for SMS
                } else {
                    Thread.sleep(100); // Small delay when queue is empty
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                logger.error("Error processing SMS event", e);
            }
        }
        logger.info("SMS processor stopped");
    }
    
    private void processPushEvents() {
        logger.info("Push processor started");
        while (!Thread.currentThread().isInterrupted() && !eventQueueService.isShuttingDown()) {
            try {
                if (!eventQueueService.isEmpty(EventType.PUSH)) {
                    Event event = eventQueueService.takeEvent(EventType.PUSH);
                    processEvent(event, 2000); // 2 seconds for push
                } else {
                    Thread.sleep(100); // Small delay when queue is empty
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                logger.error("Error processing push event", e);
            }
        }
        logger.info("Push processor stopped");
    }
    
    private void processEvent(Event event, long processingTimeMs) {
        logger.info("Processing event {} of type {}", event.getEventId(), event.getEventType());
        
        event.setStatus(EventStatus.PROCESSING);
        
        try {
            // Simulate processing time
            Thread.sleep(processingTimeMs);
            
            // Simulate random failure (10% chance)
            if (random.nextDouble() < FAILURE_RATE) {
                throw new RuntimeException("Simulated processing failure");
            }
            
            // Mark as completed
            event.setStatus(EventStatus.COMPLETED);
            event.setProcessedAt(java.time.LocalDateTime.now());
            
            logger.info("Event {} completed successfully", event.getEventId());
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            event.setStatus(EventStatus.FAILED);
            event.setErrorMessage("Processing interrupted");
            event.setProcessedAt(java.time.LocalDateTime.now());
            logger.warn("Event {} processing interrupted", event.getEventId());
        } catch (Exception e) {
            event.setStatus(EventStatus.FAILED);
            event.setErrorMessage(e.getMessage());
            event.setProcessedAt(java.time.LocalDateTime.now());
            logger.error("Event {} failed: {}", event.getEventId(), e.getMessage());
        }
        
        // Send callback
        callbackService.sendCallback(event);
    }
    
    public void shutdown() {
        logger.info("Shutting down event processors...");
        
        // Stop accepting new events
        eventQueueService.setShuttingDown(true);
        
        // Wait for all queues to be empty
        while (!eventQueueService.areAllQueuesEmpty()) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        // Shutdown executors
        shutdownExecutor(emailExecutor, "Email");
        shutdownExecutor(smsExecutor, "SMS");
        shutdownExecutor(pushExecutor, "Push");
        
        logger.info("All event processors shut down");
    }
    
    private void shutdownExecutor(ExecutorService executor, String name) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                logger.warn("{} executor did not terminate gracefully, forcing shutdown", name);
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            executor.shutdownNow();
        }
    }
}
