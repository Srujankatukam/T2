package com.nokia.grpc2sztp.controller;

import com.nokia.grpc2sztp.dto.EventDto;
import com.nokia.grpc2sztp.service.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for EventController
 */
@WebMvcTest(EventController.class)
public class EventControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private EventService eventService;
    
    private EventDto sampleEventDto;
    
    @BeforeEach
    void setUp() {
        sampleEventDto = new EventDto(
            1L,
            "Test Event",
            "test-user",
            LocalDateTime.now(),
            "SUCCESS",
            "Test impact"
        );
    }
    
    @Test
    void testGetEvents_NoFilters_Success() throws Exception {
        // Arrange
        List<EventDto> events = Arrays.asList(sampleEventDto);
        when(eventService.getAllEvents()).thenReturn(events);
        
        // Act & Assert
        mockMvc.perform(get("/user/activity"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.count").value(1))
            .andExpect(jsonPath("$.events[0].event_name").value("Test Event"))
            .andExpect(jsonPath("$.events[0].triggered_by").value("test-user"));
    }
    
    @Test
    void testGetEvents_WithTriggeredByFilter_Success() throws Exception {
        // Arrange
        List<EventDto> events = Arrays.asList(sampleEventDto);
        when(eventService.getFilteredEvents(eq("test-user"), isNull(), isNull(), isNull()))
            .thenReturn(events);
        
        // Act & Assert
        mockMvc.perform(get("/user/activity")
                .param("triggered_by", "test-user"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.count").value(1));
    }
    
    @Test
    void testRecordEvent_Success() throws Exception {
        // Arrange
        when(eventService.recordEvent(anyString(), anyString(), anyString(), anyString()))
            .thenReturn(sampleEventDto);
        
        String requestBody = """
            {
                "event_name": "Test Event",
                "triggered_by": "test-user",
                "result": "SUCCESS",
                "system_impact": "Test impact"
            }
            """;
        
        // Act & Assert
        mockMvc.perform(post("/user/activity")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.event.event_name").value("Test Event"));
    }
    
    @Test
    void testHealthCheck_Success() throws Exception {
        mockMvc.perform(get("/user/activity/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"))
            .andExpect(jsonPath("$.service").value("User Activity Tracking"));
    }
}
