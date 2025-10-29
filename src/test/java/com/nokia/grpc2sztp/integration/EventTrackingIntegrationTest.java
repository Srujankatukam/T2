package com.nokia.grpc2sztp.integration;

import com.nokia.grpc2sztp.dto.EventDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for User Activity Tracking feature
 * Tests the complete flow from controller through service to database
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class EventTrackingIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    public void testRecordAndRetrieveEvent() {
        // Create event DTO
        EventDto eventDto = new EventDto();
        eventDto.setEventName("Integration Test Event");
        eventDto.setTriggeredBy("integration-test-user");
        eventDto.setResult("SUCCESS");
        eventDto.setSystemImpact("Testing event recording");
        
        // Record event via POST
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<EventDto> request = new HttpEntity<>(eventDto, headers);
        
        ResponseEntity<Map> postResponse = restTemplate.postForEntity(
            "/user/activity", request, Map.class);
        
        // Verify POST response
        assertEquals(HttpStatus.CREATED, postResponse.getStatusCode());
        Map postBody = postResponse.getBody();
        assertNotNull(postBody);
        assertTrue((Boolean) postBody.get("success"));
        assertEquals("Event recorded successfully", postBody.get("message"));
        
        Map savedEvent = (Map) postBody.get("event");
        assertNotNull(savedEvent);
        assertEquals("Integration Test Event", savedEvent.get("event_name"));
        assertEquals("integration-test-user", savedEvent.get("triggered_by"));
        assertEquals("SUCCESS", savedEvent.get("result"));
        
        // Retrieve events via GET
        ResponseEntity<Map> getResponse = restTemplate.getForEntity(
            "/user/activity?triggered_by=integration-test-user", Map.class);
        
        // Verify GET response
        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        Map getBody = getResponse.getBody();
        assertNotNull(getBody);
        assertTrue((Boolean) getBody.get("success"));
        assertTrue((Integer) getBody.get("count") > 0);
    }
    
    @Test
    public void testEventFiltering() {
        // Test filtering by event name
        ResponseEntity<Map> response = restTemplate.getForEntity(
            "/user/activity?event_name=Integration+Test+Event", Map.class);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map body = response.getBody();
        assertNotNull(body);
        assertTrue((Boolean) body.get("success"));
    }
    
    @Test
    public void testHealthEndpoint() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
            "/user/activity/health", Map.class);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map body = response.getBody();
        assertNotNull(body);
        assertEquals("UP", body.get("status"));
        assertEquals("User Activity Tracking", body.get("service"));
    }
}
