package com.nokia.grpc2sztp.integration;

import com.nokia.grpc2sztp.dto.CertificateUsageDto;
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

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Certificate Usage Tracking feature
 * Tests the complete flow from controller through service to database
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class CertificateUsageIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    public void testTrackAndRetrieveCertificateUsage() {
        // Create certificate usage DTO
        CertificateUsageDto dto = CertificateUsageDto.builder()
            .certificateSerialNumber("INTTEST-CERT-001")
            .customerCode("INTTEST-CUST-001")
            .requestStatus("SUCCESS")
            .build();
        
        // Track usage via POST
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CertificateUsageDto> request = new HttpEntity<>(dto, headers);
        
        ResponseEntity<Map> postResponse = restTemplate.postForEntity(
            "/api/certificate-usage/track", request, Map.class);
        
        // Verify POST response
        assertEquals(HttpStatus.CREATED, postResponse.getStatusCode());
        Map postBody = postResponse.getBody();
        assertNotNull(postBody);
        assertTrue((Boolean) postBody.get("success"));
        assertEquals("Certificate usage tracked successfully", postBody.get("message"));
        
        Map savedData = (Map) postBody.get("data");
        assertNotNull(savedData);
        assertEquals("INTTEST-CERT-001", savedData.get("certificate_serial_number"));
        assertEquals("INTTEST-CUST-001", savedData.get("customer_code"));
        assertEquals("SUCCESS", savedData.get("request_status"));
        assertNotNull(savedData.get("last_used_date"));
        
        // Retrieve usage via GET
        ResponseEntity<Map> getResponse = restTemplate.getForEntity(
            "/api/certificate-usage?customer_code=INTTEST-CUST-001", Map.class);
        
        // Verify GET response
        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        Map getBody = getResponse.getBody();
        assertNotNull(getBody);
        assertTrue((Boolean) getBody.get("success"));
        assertTrue((Integer) getBody.get("count") > 0);
    }
    
    @Test
    public void testUpdateExistingCertificateUsage() {
        // Track initial usage
        CertificateUsageDto dto = CertificateUsageDto.builder()
            .certificateSerialNumber("INTTEST-CERT-002")
            .customerCode("INTTEST-CUST-002")
            .requestStatus("SUCCESS")
            .build();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CertificateUsageDto> request = new HttpEntity<>(dto, headers);
        
        ResponseEntity<Map> response1 = restTemplate.postForEntity(
            "/api/certificate-usage/track", request, Map.class);
        
        Map data1 = (Map) response1.getBody().get("data");
        String initialDate = (String) data1.get("last_used_date");
        
        // Wait a moment
        try { Thread.sleep(100); } catch (InterruptedException e) {}
        
        // Track same certificate again with different status
        dto.setRequestStatus("FAILED");
        request = new HttpEntity<>(dto, headers);
        
        ResponseEntity<Map> response2 = restTemplate.postForEntity(
            "/api/certificate-usage/track", request, Map.class);
        
        // Verify update
        assertEquals(HttpStatus.CREATED, response2.getStatusCode());
        Map data2 = (Map) response2.getBody().get("data");
        assertEquals("FAILED", data2.get("request_status"));
        assertEquals(data1.get("id"), data2.get("id")); // Same ID = updated, not new record
    }
    
    @Test
    public void testCertificateUsageBySerial() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
            "/api/certificate-usage/by-serial/INTTEST-CERT-001", Map.class);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map body = response.getBody();
        assertNotNull(body);
        assertTrue((Boolean) body.get("success"));
    }
    
    @Test
    public void testHealthEndpoint() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
            "/api/certificate-usage/health", Map.class);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map body = response.getBody();
        assertNotNull(body);
        assertEquals("UP", body.get("status"));
        assertEquals("Certificate Usage Tracking", body.get("service"));
    }
}
