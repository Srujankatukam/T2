package com.nokia.grpc2sztp.service;

import com.nokia.grpc2sztp.dto.EventDto;
import com.nokia.grpc2sztp.entity.EventEntity;
import com.nokia.grpc2sztp.repository.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for managing User Activity Events
 * 
 * Handles business logic for:
 * - Recording new events
 * - Retrieving events with filtering
 * - Converting between Entity and DTO representations
 */
@Service
public class EventService {
    
    private static final Logger logger = LoggerFactory.getLogger(EventService.class);
    
    private final EventRepository eventRepository;
    
    @Autowired
    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }
    
    /**
     * Record a new event in the system
     * 
     * @param eventName short description of what happened
     * @param triggeredBy user or system component that triggered it
     * @return the saved event as DTO
     */
    @Transactional
    public EventDto recordEvent(String eventName, String triggeredBy) {
        return recordEvent(eventName, triggeredBy, null, null);
    }
    
    /**
     * Record a new event with result information
     * 
     * @param eventName short description of what happened
     * @param triggeredBy user or system component that triggered it
     * @param result outcome of the event (e.g., SUCCESS, FAILURE)
     * @return the saved event as DTO
     */
    @Transactional
    public EventDto recordEvent(String eventName, String triggeredBy, String result) {
        return recordEvent(eventName, triggeredBy, result, null);
    }
    
    /**
     * Record a new event with complete information
     * 
     * @param eventName short description of what happened
     * @param triggeredBy user or system component that triggered it
     * @param result outcome of the event (e.g., SUCCESS, FAILURE)
     * @param systemImpact notes on which system parts were affected
     * @return the saved event as DTO
     */
    @Transactional
    public EventDto recordEvent(String eventName, String triggeredBy, String result, String systemImpact) {
        logger.info("Recording event: {} triggered by {} with result: {}", 
                    eventName, triggeredBy, result);
        
        EventEntity event = new EventEntity(eventName, triggeredBy, result, systemImpact);
        EventEntity savedEvent = eventRepository.save(event);
        
        logger.debug("Event recorded with ID: {}", savedEvent.getId());
        return EventDto.fromEntity(savedEvent);
    }
    
    /**
     * Get all events sorted by timestamp (descending)
     * 
     * @return list of all events as DTOs
     */
    public List<EventDto> getAllEvents() {
        logger.info("Retrieving all events");
        List<EventEntity> events = eventRepository.findAllByOrderByTimestampDesc();
        return events.stream()
                     .map(EventDto::fromEntity)
                     .collect(Collectors.toList());
    }
    
    /**
     * Get events with optional filters
     * 
     * @param triggeredBy optional filter by user/component
     * @param eventName optional filter by event name
     * @param from optional filter by start date
     * @param to optional filter by end date
     * @return list of filtered events as DTOs
     */
    public List<EventDto> getFilteredEvents(String triggeredBy, String eventName, 
                                            LocalDateTime from, LocalDateTime to) {
        logger.info("Retrieving filtered events - triggeredBy: {}, eventName: {}, from: {}, to: {}", 
                    triggeredBy, eventName, from, to);
        
        List<EventEntity> events = eventRepository.findByFilters(triggeredBy, eventName, from, to);
        
        logger.debug("Found {} events matching filters", events.size());
        return events.stream()
                     .map(EventDto::fromEntity)
                     .collect(Collectors.toList());
    }
    
    /**
     * Get events by triggered by
     * 
     * @param triggeredBy user or component identifier
     * @return list of events as DTOs
     */
    public List<EventDto> getEventsByTriggeredBy(String triggeredBy) {
        logger.info("Retrieving events triggered by: {}", triggeredBy);
        List<EventEntity> events = eventRepository.findByTriggeredBy(triggeredBy);
        return events.stream()
                     .map(EventDto::fromEntity)
                     .collect(Collectors.toList());
    }
    
    /**
     * Get events by event name
     * 
     * @param eventName the name of the event
     * @return list of events as DTOs
     */
    public List<EventDto> getEventsByEventName(String eventName) {
        logger.info("Retrieving events with name: {}", eventName);
        List<EventEntity> events = eventRepository.findByEventName(eventName);
        return events.stream()
                     .map(EventDto::fromEntity)
                     .collect(Collectors.toList());
    }
    
    /**
     * Get events within a date range
     * 
     * @param from start of the date range
     * @param to end of the date range
     * @return list of events as DTOs
     */
    public List<EventDto> getEventsByDateRange(LocalDateTime from, LocalDateTime to) {
        logger.info("Retrieving events between {} and {}", from, to);
        List<EventEntity> events = eventRepository.findByTimestampBetween(from, to);
        return events.stream()
                     .map(EventDto::fromEntity)
                     .collect(Collectors.toList());
    }
}
