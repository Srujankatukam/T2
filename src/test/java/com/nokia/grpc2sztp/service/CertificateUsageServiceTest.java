package com.nokia.grpc2sztp.service;

import com.nokia.grpc2sztp.dto.CertificateUsageDto;
import com.nokia.grpc2sztp.entity.CertificateUsage;
import com.nokia.grpc2sztp.repository.CertificateUsageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CertificateUsageService
 */
@ExtendWith(MockitoExtension.class)
public class CertificateUsageServiceTest {
    
    @Mock
    private CertificateUsageRepository certificateUsageRepository;
    
    @InjectMocks
    private CertificateUsageService certificateUsageService;
    
    private CertificateUsage sampleUsage;
    
    @BeforeEach
    void setUp() {
        sampleUsage = CertificateUsage.builder()
                .id(1L)
                .certificateSerialNumber("ABC123456")
                .customerCode("CUST001")
                .lastUsedDate(LocalDateTime.now())
                .requestStatus("SUCCESS")
                .createdAt(LocalDateTime.now())
                .build();
    }
    
    @Test
    void testTrackCertificateUsage_NewRecord_Success() {
        // Arrange
        when(certificateUsageRepository.findByCertificateSerialNumberAndCustomerCode(anyString(), anyString()))
                .thenReturn(Optional.empty());
        when(certificateUsageRepository.save(any(CertificateUsage.class))).thenReturn(sampleUsage);
        
        // Act
        CertificateUsageDto result = certificateUsageService.trackCertificateUsage(
                "ABC123456", "CUST001", "SUCCESS");
        
        // Assert
        assertNotNull(result);
        assertEquals("ABC123456", result.getCertificateSerialNumber());
        assertEquals("CUST001", result.getCustomerCode());
        assertEquals("SUCCESS", result.getRequestStatus());
        verify(certificateUsageRepository, times(1)).save(any(CertificateUsage.class));
    }
    
    @Test
    void testTrackCertificateUsage_UpdateExisting_Success() {
        // Arrange
        when(certificateUsageRepository.findByCertificateSerialNumberAndCustomerCode(anyString(), anyString()))
                .thenReturn(Optional.of(sampleUsage));
        when(certificateUsageRepository.save(any(CertificateUsage.class))).thenReturn(sampleUsage);
        
        // Act
        CertificateUsageDto result = certificateUsageService.trackCertificateUsage(
                "ABC123456", "CUST001", "FAILED");
        
        // Assert
        assertNotNull(result);
        verify(certificateUsageRepository, times(1)).findByCertificateSerialNumberAndCustomerCode(anyString(), anyString());
        verify(certificateUsageRepository, times(1)).save(any(CertificateUsage.class));
    }
    
    @Test
    void testGetAllCertificateUsages_Success() {
        // Arrange
        List<CertificateUsage> usages = Arrays.asList(sampleUsage);
        when(certificateUsageRepository.findAllByOrderByLastUsedDateDesc()).thenReturn(usages);
        
        // Act
        List<CertificateUsageDto> result = certificateUsageService.getAllCertificateUsages();
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("ABC123456", result.get(0).getCertificateSerialNumber());
        verify(certificateUsageRepository, times(1)).findAllByOrderByLastUsedDateDesc();
    }
    
    @Test
    void testGetCertificateUsagesBySerialNumber_Success() {
        // Arrange
        List<CertificateUsage> usages = Arrays.asList(sampleUsage);
        when(certificateUsageRepository.findByCertificateSerialNumber("ABC123456")).thenReturn(usages);
        
        // Act
        List<CertificateUsageDto> result = certificateUsageService
                .getCertificateUsagesBySerialNumber("ABC123456");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("ABC123456", result.get(0).getCertificateSerialNumber());
        verify(certificateUsageRepository, times(1)).findByCertificateSerialNumber("ABC123456");
    }
    
    @Test
    void testGetCertificateUsagesByCustomerCode_Success() {
        // Arrange
        List<CertificateUsage> usages = Arrays.asList(sampleUsage);
        when(certificateUsageRepository.findByCustomerCode("CUST001")).thenReturn(usages);
        
        // Act
        List<CertificateUsageDto> result = certificateUsageService
                .getCertificateUsagesByCustomerCode("CUST001");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("CUST001", result.get(0).getCustomerCode());
        verify(certificateUsageRepository, times(1)).findByCustomerCode("CUST001");
    }
    
    @Test
    void testGetCertificateUsagesByStatus_Success() {
        // Arrange
        List<CertificateUsage> usages = Arrays.asList(sampleUsage);
        when(certificateUsageRepository.findByRequestStatus("SUCCESS")).thenReturn(usages);
        
        // Act
        List<CertificateUsageDto> result = certificateUsageService
                .getCertificateUsagesByStatus("SUCCESS");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("SUCCESS", result.get(0).getRequestStatus());
        verify(certificateUsageRepository, times(1)).findByRequestStatus("SUCCESS");
    }
    
    @Test
    void testGetFilteredCertificateUsages_Success() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        LocalDateTime endDate = LocalDateTime.now();
        List<CertificateUsage> usages = Arrays.asList(sampleUsage);
        when(certificateUsageRepository.findByFilters(anyString(), anyString(), anyString(), any(), any()))
                .thenReturn(usages);
        
        // Act
        List<CertificateUsageDto> result = certificateUsageService.getFilteredCertificateUsages(
                "ABC123456", "CUST001", "SUCCESS", startDate, endDate);
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(certificateUsageRepository, times(1)).findByFilters(anyString(), anyString(), anyString(), any(), any());
    }
}
