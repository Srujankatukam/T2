package com.nokia.grpc2sztp.controller;

import com.nokia.grpc2sztp.dto.EventDto;
import com.nokia.grpc2sztp.service.EventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for User Activity Tracking
 * 
 * Provides endpoints to:
 * - View all user activities
 * - Filter activities by various criteria
 * - Record new activities (for testing purposes)
 * 
 * Base path: /user/activity
 */
@RestController
@RequestMapping("/user/activity")
public class EventController {
    
    private static final Logger logger = LoggerFactory.getLogger(EventController.class);
    
    private final EventService eventService;
    
    @Autowired
    public EventController(EventService eventService) {
        this.eventService = eventService;
    }
    
    /**
     * GET /user/activity
     * 
     * Returns a list of all events with optional filters
     * 
     * Query Parameters:
     * - triggered_by: Filter by user or system component (optional)
     * - event_name: Filter by event name (optional)
     * - from: Start of date range in ISO format (optional, e.g., 2025-10-01T00:00:00)
     * - to: End of date range in ISO format (optional, e.g., 2025-10-28T23:59:59)
     * 
     * Returns: List of events sorted by timestamp (descending)
     * 
     * Example: GET /user/activity?triggered_by=admin@nokia.com&from=2025-10-01T00:00:00
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getEvents(
            @RequestParam(name = "triggered_by", required = false) String triggeredBy,
            @RequestParam(name = "event_name", required = false) String eventName,
            @RequestParam(name = "from", required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(name = "to", required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        
        logger.info("GET /user/activity - triggeredBy: {}, eventName: {}, from: {}, to: {}", 
                    triggeredBy, eventName, from, to);
        
        try {
            List<EventDto> events;
            
            // If any filter is provided, use filtered query
            if (triggeredBy != null || eventName != null || from != null || to != null) {
                events = eventService.getFilteredEvents(triggeredBy, eventName, from, to);
            } else {
                // Otherwise get all events
                events = eventService.getAllEvents();
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", events.size());
            response.put("events", events);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error retrieving events", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve events: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * POST /user/activity
     * 
     * Manually record a new event (primarily for testing purposes)
     * 
     * Request Body (JSON):
     * {
     *   "event_name": "Manual Event",
     *   "triggered_by": "admin@nokia.com",
     *   "result": "SUCCESS",
     *   "system_impact": "Test event recorded"
     * }
     * 
     * Returns: The created event with generated ID and timestamp
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> recordEvent(@RequestBody EventDto eventDto) {
        logger.info("POST /user/activity - Recording event: {}", eventDto.getEventName());
        
        try {
            EventDto savedEvent = eventService.recordEvent(
                eventDto.getEventName(),
                eventDto.getTriggeredBy(),
                eventDto.getResult(),
                eventDto.getSystemImpact()
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Event recorded successfully");
            response.put("event", savedEvent);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            logger.error("Error recording event", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to record event: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * GET /user/activity/health
     * 
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "User Activity Tracking");
        response.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(response);
    }
}
