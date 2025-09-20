package com.example.eventnotificationsystem.config;

import com.example.eventnotificationsystem.service.EventProcessorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Component;

@Component
public class ApplicationConfig implements CommandLineRunner, ApplicationListener<ContextClosedEvent> {
    
    private static final Logger logger = LoggerFactory.getLogger(ApplicationConfig.class);
    
    @Autowired
    private EventProcessorService eventProcessorService;
    
    @Override
    public void run(String... args) throws Exception {
        logger.info("Starting Event Notification System...");
        eventProcessorService.startProcessing();
        logger.info("Event Notification System started successfully");
    }
    
    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        logger.info("Application is shutting down...");
        eventProcessorService.shutdown();
        logger.info("Application shutdown completed");
    }
}
