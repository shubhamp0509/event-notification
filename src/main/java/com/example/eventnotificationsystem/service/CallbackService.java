package com.example.eventnotificationsystem.service;

import com.example.eventnotificationsystem.model.CallbackRequest;
import com.example.eventnotificationsystem.model.Event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
public class CallbackService {
    
    private static final Logger logger = LoggerFactory.getLogger(CallbackService.class);
    
    private final WebClient webClient;
    
    public CallbackService() {
        this.webClient = WebClient.builder()
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
                .build();
    }
    
    public void sendCallback(Event event) {
        try {
            CallbackRequest callbackRequest = createCallbackRequest(event);
            
            logger.info("Sending callback for event {} to {}", event.getEventId(), event.getCallbackUrl());
            
            webClient.post()
                    .uri(event.getCallbackUrl())
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .body(Mono.just(callbackRequest), CallbackRequest.class)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(10))
                    .doOnSuccess(response -> logger.info("Callback sent successfully for event {}", event.getEventId()))
                    .doOnError(error -> logger.error("Failed to send callback for event {}: {}", event.getEventId(), error.getMessage()))
                    .subscribe();
                    
        } catch (Exception e) {
            logger.error("Error sending callback for event {}: {}", event.getEventId(), e.getMessage());
        }
    }
    
    private CallbackRequest createCallbackRequest(Event event) {
        if (event.getStatus() == com.example.eventnotificationsystem.model.EventStatus.COMPLETED) {
            return new CallbackRequest(
                    event.getEventId(),
                    event.getStatus(),
                    event.getEventType(),
                    event.getProcessedAt()
            );
        } else {
            return new CallbackRequest(
                    event.getEventId(),
                    event.getStatus(),
                    event.getEventType(),
                    event.getProcessedAt(),
                    event.getErrorMessage()
            );
        }
    }
}
