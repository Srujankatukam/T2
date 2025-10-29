package com.nokia.grpc2sztp.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entity class representing certificate_usage table for Certificate Usage Tracking
 * 
 * This entity tracks certificate usage information including:
 * - Certificate serial numbers
 * - Customer/organization codes
 * - Last usage timestamps
 * - Request status (SUCCESS, FAILED, PENDING)
 */
@Entity
@Table(name = "certificate_usage", indexes = {
    @Index(name = "idx_certificate_serial", columnList = "certificate_serial_number"),
    @Index(name = "idx_customer_code", columnList = "customer_code"),
    @Index(name = "idx_last_used_date", columnList = "last_used_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CertificateUsage {
    
    /**
     * Primary key - auto-generated ID for each certificate usage record
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Certificate serial number used in the request
     */
    @Column(name = "certificate_serial_number", nullable = false, length = 255)
    private String certificateSerialNumber;
    
    /**
     * Customer or organization code associated with the certificate
     */
    @Column(name = "customer_code", nullable = false, length = 100)
    private String customerCode;
    
    /**
     * Timestamp of the last time this certificate was used
     */
    @Column(name = "last_used_date", nullable = false)
    private LocalDateTime lastUsedDate;
    
    /**
     * Status of the request (e.g., SUCCESS, FAILED, PENDING)
     */
    @Column(name = "request_status", nullable = false, length = 50)
    private String requestStatus;
    
    /**
     * Timestamp when this record was created
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Timestamp when this record was last updated
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * Pre-persist callback to set creation timestamp
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (lastUsedDate == null) {
            lastUsedDate = LocalDateTime.now();
        }
    }
    
    /**
     * Pre-update callback to set update timestamp
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
