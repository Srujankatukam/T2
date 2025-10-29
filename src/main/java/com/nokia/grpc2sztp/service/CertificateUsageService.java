package com.nokia.grpc2sztp.service;

import com.nokia.grpc2sztp.dto.CertificateUsageDto;
import com.nokia.grpc2sztp.entity.CertificateUsage;
import com.nokia.grpc2sztp.repository.CertificateUsageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for managing Certificate Usage records
 * 
 * Handles business logic for:
 * - Recording new certificate usage
 * - Updating existing usage records
 * - Retrieving usage records with filtering
 * - Converting between Entity and DTO representations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CertificateUsageService {
    
    private final CertificateUsageRepository certificateUsageRepository;
    
    /**
     * Track certificate usage - creates new record or updates existing one
     * 
     * If a record with the same certificate serial number and customer code exists,
     * it updates the last_used_date and request_status. Otherwise, creates a new record.
     * 
     * @param certificateSerialNumber the certificate serial number
     * @param customerCode the customer code
     * @param requestStatus the request status (SUCCESS, FAILED, PENDING)
     * @return the saved certificate usage as DTO
     */
    @Transactional
    public CertificateUsageDto trackCertificateUsage(
            String certificateSerialNumber,
            String customerCode,
            String requestStatus) {
        
        log.info("Tracking certificate usage - Serial: {}, Customer: {}, Status: {}", 
                certificateSerialNumber, customerCode, requestStatus);
        
        // Check if a record already exists for this certificate and customer
        CertificateUsage usage = certificateUsageRepository
                .findByCertificateSerialNumberAndCustomerCode(certificateSerialNumber, customerCode)
                .orElse(null);
        
        if (usage != null) {
            // Update existing record
            log.debug("Updating existing certificate usage record with ID: {}", usage.getId());
            usage.setLastUsedDate(LocalDateTime.now());
            usage.setRequestStatus(requestStatus);
        } else {
            // Create new record
            log.debug("Creating new certificate usage record");
            usage = CertificateUsage.builder()
                    .certificateSerialNumber(certificateSerialNumber)
                    .customerCode(customerCode)
                    .lastUsedDate(LocalDateTime.now())
                    .requestStatus(requestStatus)
                    .build();
        }
        
        CertificateUsage savedUsage = certificateUsageRepository.save(usage);
        log.info("Certificate usage tracked successfully with ID: {}", savedUsage.getId());
        
        return CertificateUsageDto.fromEntity(savedUsage);
    }
    
    /**
     * Track certificate usage using DTO
     * 
     * @param dto the certificate usage DTO containing all information
     * @return the saved certificate usage as DTO
     */
    @Transactional
    public CertificateUsageDto trackCertificateUsage(CertificateUsageDto dto) {
        return trackCertificateUsage(
                dto.getCertificateSerialNumber(),
                dto.getCustomerCode(),
                dto.getRequestStatus()
        );
    }
    
    /**
     * Get all certificate usage records sorted by last used date (descending)
     * 
     * @return list of all certificate usage records as DTOs
     */
    public List<CertificateUsageDto> getAllCertificateUsages() {
        log.info("Retrieving all certificate usage records");
        List<CertificateUsage> usages = certificateUsageRepository.findAllByOrderByLastUsedDateDesc();
        log.debug("Found {} certificate usage records", usages.size());
        return usages.stream()
                .map(CertificateUsageDto::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get certificate usage records with optional filters
     * 
     * @param certificateSerialNumber optional filter by certificate serial number
     * @param customerCode optional filter by customer code
     * @param requestStatus optional filter by request status
     * @param startDate optional filter by start date
     * @param endDate optional filter by end date
     * @return list of filtered certificate usage records as DTOs
     */
    public List<CertificateUsageDto> getFilteredCertificateUsages(
            String certificateSerialNumber,
            String customerCode,
            String requestStatus,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        
        log.info("Retrieving filtered certificate usages - Serial: {}, Customer: {}, Status: {}, Range: {} to {}", 
                certificateSerialNumber, customerCode, requestStatus, startDate, endDate);
        
        List<CertificateUsage> usages = certificateUsageRepository.findByFilters(
                certificateSerialNumber, customerCode, requestStatus, startDate, endDate);
        
        log.debug("Found {} certificate usage records matching filters", usages.size());
        return usages.stream()
                .map(CertificateUsageDto::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get certificate usage records by certificate serial number
     * 
     * @param certificateSerialNumber the certificate serial number
     * @return list of certificate usage records as DTOs
     */
    public List<CertificateUsageDto> getCertificateUsagesBySerialNumber(String certificateSerialNumber) {
        log.info("Retrieving certificate usages by serial number: {}", certificateSerialNumber);
        List<CertificateUsage> usages = certificateUsageRepository
                .findByCertificateSerialNumber(certificateSerialNumber);
        return usages.stream()
                .map(CertificateUsageDto::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get certificate usage records by customer code
     * 
     * @param customerCode the customer code
     * @return list of certificate usage records as DTOs
     */
    public List<CertificateUsageDto> getCertificateUsagesByCustomerCode(String customerCode) {
        log.info("Retrieving certificate usages by customer code: {}", customerCode);
        List<CertificateUsage> usages = certificateUsageRepository.findByCustomerCode(customerCode);
        return usages.stream()
                .map(CertificateUsageDto::fromEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Get certificate usage records by request status
     * 
     * @param requestStatus the request status (SUCCESS, FAILED, PENDING)
     * @return list of certificate usage records as DTOs
     */
    public List<CertificateUsageDto> getCertificateUsagesByStatus(String requestStatus) {
        log.info("Retrieving certificate usages by status: {}", requestStatus);
        List<CertificateUsage> usages = certificateUsageRepository.findByRequestStatus(requestStatus);
        return usages.stream()
                .map(CertificateUsageDto::fromEntity)
                .collect(Collectors.toList());
    }
}
