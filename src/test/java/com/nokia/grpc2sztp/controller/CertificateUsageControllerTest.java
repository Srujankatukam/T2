package com.nokia.grpc2sztp.controller;

import com.nokia.grpc2sztp.dto.CertificateUsageDto;
import com.nokia.grpc2sztp.service.CertificateUsageService;
import com.nokia.grpc2sztp.service.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for CertificateUsageController
 */
@WebMvcTest(controllers = CertificateUsageController.class,
    excludeAutoConfiguration = {org.springframework.boot.autoconfigure.aop.AopAutoConfiguration.class})
public class CertificateUsageControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private CertificateUsageService certificateUsageService;
    
    @MockBean
    private EventService eventService;
    
    private CertificateUsageDto sampleUsageDto;
    
    @BeforeEach
    void setUp() {
        sampleUsageDto = CertificateUsageDto.builder()
                .id(1L)
                .certificateSerialNumber("ABC123456")
                .customerCode("CUST001")
                .lastUsedDate(LocalDateTime.now())
                .requestStatus("SUCCESS")
                .createdAt(LocalDateTime.now())
                .build();
    }
    
    @Test
    void testTrackCertificateUsage_Success() throws Exception {
        // Arrange
        when(certificateUsageService.trackCertificateUsage(any(CertificateUsageDto.class)))
                .thenReturn(sampleUsageDto);
        
        String requestBody = """
            {
                "certificate_serial_number": "ABC123456",
                "customer_code": "CUST001",
                "request_status": "SUCCESS"
            }
            """;
        
        // Act & Assert
        mockMvc.perform(post("/api/certificate-usage/track")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.certificate_serial_number").value("ABC123456"))
                .andExpect(jsonPath("$.data.customer_code").value("CUST001"));
    }
    
    @Test
    void testTrackCertificateUsage_MissingSerialNumber_BadRequest() throws Exception {
        // Arrange
        String requestBody = """
            {
                "customer_code": "CUST001",
                "request_status": "SUCCESS"
            }
            """;
        
        // Act & Assert
        mockMvc.perform(post("/api/certificate-usage/track")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }
    
    @Test
    void testGetCertificateUsages_NoFilters_Success() throws Exception {
        // Arrange
        List<CertificateUsageDto> usages = Arrays.asList(sampleUsageDto);
        when(certificateUsageService.getAllCertificateUsages()).thenReturn(usages);
        
        // Act & Assert
        mockMvc.perform(get("/api/certificate-usage"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.data[0].certificate_serial_number").value("ABC123456"));
    }
    
    @Test
    void testGetCertificateUsages_WithCustomerCodeFilter_Success() throws Exception {
        // Arrange
        List<CertificateUsageDto> usages = Arrays.asList(sampleUsageDto);
        when(certificateUsageService.getFilteredCertificateUsages(
                null, "CUST001", null, null, null)).thenReturn(usages);
        
        // Act & Assert
        mockMvc.perform(get("/api/certificate-usage")
                .param("customer_code", "CUST001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.count").value(1));
    }
    
    @Test
    void testGetCertificateUsagesBySerial_Success() throws Exception {
        // Arrange
        List<CertificateUsageDto> usages = Arrays.asList(sampleUsageDto);
        when(certificateUsageService.getCertificateUsagesBySerialNumber("ABC123456"))
                .thenReturn(usages);
        
        // Act & Assert
        mockMvc.perform(get("/api/certificate-usage/by-serial/ABC123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.count").value(1));
    }
    
    @Test
    void testGetCertificateUsagesByCustomer_Success() throws Exception {
        // Arrange
        List<CertificateUsageDto> usages = Arrays.asList(sampleUsageDto);
        when(certificateUsageService.getCertificateUsagesByCustomerCode("CUST001"))
                .thenReturn(usages);
        
        // Act & Assert
        mockMvc.perform(get("/api/certificate-usage/by-customer/CUST001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.count").value(1));
    }
    
    @Test
    void testGetCertificateUsagesByStatus_Success() throws Exception {
        // Arrange
        List<CertificateUsageDto> usages = Arrays.asList(sampleUsageDto);
        when(certificateUsageService.getCertificateUsagesByStatus("SUCCESS"))
                .thenReturn(usages);
        
        // Act & Assert
        mockMvc.perform(get("/api/certificate-usage/by-status/SUCCESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.count").value(1));
    }
    
    @Test
    void testHealthCheck_Success() throws Exception {
        mockMvc.perform(get("/api/certificate-usage/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("Certificate Usage Tracking"));
    }
}
