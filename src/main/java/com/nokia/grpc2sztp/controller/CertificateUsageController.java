package com.nokia.grpc2sztp.controller;

import com.nokia.grpc2sztp.dto.CertificateUsageDto;
import com.nokia.grpc2sztp.service.CertificateUsageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Certificate Usage Tracking
 * 
 * Provides endpoints to:
 * - Track certificate usage (create or update records)
 * - View all certificate usage records
 * - Filter certificate usage by various criteria
 * 
 * Base path: /api/certificate-usage
 */
@RestController
@RequestMapping("/api/certificate-usage")
@RequiredArgsConstructor
@Slf4j
public class CertificateUsageController {
    
    private final CertificateUsageService certificateUsageService;
    
    /**
     * POST /api/certificate-usage/track
     * 
     * Track certificate usage - creates new record or updates existing one
     * 
     * Request Body (JSON):
     * {
     *   "certificate_serial_number": "ABC123456",
     *   "customer_code": "CUST001",
     *   "request_status": "SUCCESS"
     * }
     * 
     * Returns: The created or updated certificate usage record
     */
    @PostMapping("/track")
    public ResponseEntity<Map<String, Object>> trackCertificateUsage(
            @RequestBody CertificateUsageDto certificateUsageDto) {
        
        log.info("POST /api/certificate-usage/track - Serial: {}, Customer: {}", 
                certificateUsageDto.getCertificateSerialNumber(), 
                certificateUsageDto.getCustomerCode());
        
        try {
            // Validate required fields
            if (certificateUsageDto.getCertificateSerialNumber() == null || 
                certificateUsageDto.getCertificateSerialNumber().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "certificate_serial_number is required"
                ));
            }
            
            if (certificateUsageDto.getCustomerCode() == null || 
                certificateUsageDto.getCustomerCode().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "customer_code is required"
                ));
            }
            
            if (certificateUsageDto.getRequestStatus() == null || 
                certificateUsageDto.getRequestStatus().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "request_status is required"
                ));
            }
            
            CertificateUsageDto savedUsage = certificateUsageService
                    .trackCertificateUsage(certificateUsageDto);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Certificate usage tracked successfully");
            response.put("data", savedUsage);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            log.error("Error tracking certificate usage", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to track certificate usage: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * GET /api/certificate-usage
     * 
     * Get all certificate usage records with optional filters
     * 
     * Query Parameters (all optional):
     * - certificate_serial_number: Filter by certificate serial number
     * - customer_code: Filter by customer code
     * - request_status: Filter by request status (SUCCESS, FAILED, PENDING)
     * - start_date: Start of date range (ISO format: 2025-10-01T00:00:00)
     * - end_date: End of date range (ISO format: 2025-10-28T23:59:59)
     * 
     * Returns: List of certificate usage records sorted by most recent first
     * 
     * Examples:
     * - GET /api/certificate-usage
     * - GET /api/certificate-usage?customer_code=CUST001
     * - GET /api/certificate-usage?request_status=SUCCESS
     * - GET /api/certificate-usage?start_date=2025-10-01T00:00:00
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getCertificateUsages(
            @RequestParam(name = "certificate_serial_number", required = false) String certificateSerialNumber,
            @RequestParam(name = "customer_code", required = false) String customerCode,
            @RequestParam(name = "request_status", required = false) String requestStatus,
            @RequestParam(name = "start_date", required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(name = "end_date", required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        log.info("GET /api/certificate-usage - Filters: Serial={}, Customer={}, Status={}, Range={} to {}", 
                certificateSerialNumber, customerCode, requestStatus, startDate, endDate);
        
        try {
            List<CertificateUsageDto> usages;
            
            // If any filter is provided, use filtered query
            if (certificateSerialNumber != null || customerCode != null || 
                requestStatus != null || startDate != null || endDate != null) {
                usages = certificateUsageService.getFilteredCertificateUsages(
                        certificateSerialNumber, customerCode, requestStatus, startDate, endDate);
            } else {
                // Otherwise get all usages
                usages = certificateUsageService.getAllCertificateUsages();
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", usages.size());
            response.put("data", usages);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error retrieving certificate usages", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve certificate usages: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * GET /api/certificate-usage/by-serial/{serialNumber}
     * 
     * Get all certificate usage records for a specific certificate serial number
     * 
     * @param serialNumber the certificate serial number
     * @return list of certificate usage records
     */
    @GetMapping("/by-serial/{serialNumber}")
    public ResponseEntity<Map<String, Object>> getCertificateUsagesBySerial(
            @PathVariable String serialNumber) {
        
        log.info("GET /api/certificate-usage/by-serial/{}", serialNumber);
        
        try {
            List<CertificateUsageDto> usages = certificateUsageService
                    .getCertificateUsagesBySerialNumber(serialNumber);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", usages.size());
            response.put("data", usages);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error retrieving certificate usages by serial number", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve certificate usages: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * GET /api/certificate-usage/by-customer/{customerCode}
     * 
     * Get all certificate usage records for a specific customer
     * 
     * @param customerCode the customer code
     * @return list of certificate usage records
     */
    @GetMapping("/by-customer/{customerCode}")
    public ResponseEntity<Map<String, Object>> getCertificateUsagesByCustomer(
            @PathVariable String customerCode) {
        
        log.info("GET /api/certificate-usage/by-customer/{}", customerCode);
        
        try {
            List<CertificateUsageDto> usages = certificateUsageService
                    .getCertificateUsagesByCustomerCode(customerCode);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", usages.size());
            response.put("data", usages);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error retrieving certificate usages by customer code", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve certificate usages: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * GET /api/certificate-usage/by-status/{status}
     * 
     * Get all certificate usage records with a specific status
     * 
     * @param status the request status (SUCCESS, FAILED, PENDING)
     * @return list of certificate usage records
     */
    @GetMapping("/by-status/{status}")
    public ResponseEntity<Map<String, Object>> getCertificateUsagesByStatus(
            @PathVariable String status) {
        
        log.info("GET /api/certificate-usage/by-status/{}", status);
        
        try {
            List<CertificateUsageDto> usages = certificateUsageService
                    .getCertificateUsagesByStatus(status);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", usages.size());
            response.put("data", usages);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error retrieving certificate usages by status", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Failed to retrieve certificate usages: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * GET /api/certificate-usage/health
     * 
     * Health check endpoint for certificate usage tracking service
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Certificate Usage Tracking");
        response.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(response);
    }
}
