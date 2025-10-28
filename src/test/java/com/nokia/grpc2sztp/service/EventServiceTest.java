package com.nokia.grpc2sztp.service;

import com.nokia.grpc2sztp.dto.EventDto;
import com.nokia.grpc2sztp.entity.EventEntity;
import com.nokia.grpc2sztp.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for EventService
 */
@ExtendWith(MockitoExtension.class)
public class EventServiceTest {
    
    @Mock
    private EventRepository eventRepository;
    
    @InjectMocks
    private EventService eventService;
    
    private EventEntity sampleEvent;
    
    @BeforeEach
    void setUp() {
        sampleEvent = new EventEntity();
        sampleEvent.setId(1L);
        sampleEvent.setEventName("Test Event");
        sampleEvent.setTriggeredBy("test-user");
        sampleEvent.setTimestamp(LocalDateTime.now());
        sampleEvent.setResult("SUCCESS");
        sampleEvent.setSystemImpact("Test impact");
    }
    
    @Test
    void testRecordEvent_Success() {
        // Arrange
        when(eventRepository.save(any(EventEntity.class))).thenReturn(sampleEvent);
        
        // Act
        EventDto result = eventService.recordEvent("Test Event", "test-user", "SUCCESS", "Test impact");
        
        // Assert
        assertNotNull(result);
        assertEquals("Test Event", result.getEventName());
        assertEquals("test-user", result.getTriggeredBy());
        assertEquals("SUCCESS", result.getResult());
        verify(eventRepository, times(1)).save(any(EventEntity.class));
    }
    
    @Test
    void testGetAllEvents_Success() {
        // Arrange
        List<EventEntity> events = Arrays.asList(sampleEvent);
        when(eventRepository.findAllByOrderByTimestampDesc()).thenReturn(events);
        
        // Act
        List<EventDto> result = eventService.getAllEvents();
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Event", result.get(0).getEventName());
        verify(eventRepository, times(1)).findAllByOrderByTimestampDesc();
    }
    
    @Test
    void testGetFilteredEvents_WithAllFilters() {
        // Arrange
        LocalDateTime from = LocalDateTime.now().minusDays(1);
        LocalDateTime to = LocalDateTime.now();
        List<EventEntity> events = Arrays.asList(sampleEvent);
        when(eventRepository.findByFilters("test-user", "Test Event", from, to)).thenReturn(events);
        
        // Act
        List<EventDto> result = eventService.getFilteredEvents("test-user", "Test Event", from, to);
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(eventRepository, times(1)).findByFilters("test-user", "Test Event", from, to);
    }
    
    @Test
    void testGetEventsByTriggeredBy_Success() {
        // Arrange
        List<EventEntity> events = Arrays.asList(sampleEvent);
        when(eventRepository.findByTriggeredBy("test-user")).thenReturn(events);
        
        // Act
        List<EventDto> result = eventService.getEventsByTriggeredBy("test-user");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("test-user", result.get(0).getTriggeredBy());
        verify(eventRepository, times(1)).findByTriggeredBy("test-user");
    }
    
    @Test
    void testRecordEvent_MinimalInfo() {
        // Arrange
        EventEntity minimalEvent = new EventEntity("Simple Event", "user");
        minimalEvent.setId(2L);
        when(eventRepository.save(any(EventEntity.class))).thenReturn(minimalEvent);
        
        // Act
        EventDto result = eventService.recordEvent("Simple Event", "user");
        
        // Assert
        assertNotNull(result);
        assertEquals("Simple Event", result.getEventName());
        assertEquals("user", result.getTriggeredBy());
        assertNull(result.getResult());
        assertNull(result.getSystemImpact());
        verify(eventRepository, times(1)).save(any(EventEntity.class));
    }
}
