package com.nokia.grpc2sztp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.nokia.grpc2sztp.entity.CertificateUsage;
import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO for Certificate Usage API requests and responses
 * 
 * Used to transfer certificate usage data between the API layer and client,
 * ensuring clean separation from the internal entity representation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CertificateUsageDto {
    
    private Long id;
    
    @JsonProperty("certificate_serial_number")
    private String certificateSerialNumber;
    
    @JsonProperty("customer_code")
    private String customerCode;
    
    @JsonProperty("last_used_date")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime lastUsedDate;
    
    @JsonProperty("request_status")
    private String requestStatus;
    
    @JsonProperty("created_at")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonProperty("updated_at")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
    
    /**
     * Convert a CertificateUsage entity to DTO
     * 
     * @param entity the certificate usage entity
     * @return the DTO representation
     */
    public static CertificateUsageDto fromEntity(CertificateUsage entity) {
        if (entity == null) {
            return null;
        }
        return CertificateUsageDto.builder()
                .id(entity.getId())
                .certificateSerialNumber(entity.getCertificateSerialNumber())
                .customerCode(entity.getCustomerCode())
                .lastUsedDate(entity.getLastUsedDate())
                .requestStatus(entity.getRequestStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
    
    /**
     * Convert this DTO to a CertificateUsage entity
     * 
     * @return the entity representation
     */
    public CertificateUsage toEntity() {
        return CertificateUsage.builder()
                .id(this.id)
                .certificateSerialNumber(this.certificateSerialNumber)
                .customerCode(this.customerCode)
                .lastUsedDate(this.lastUsedDate)
                .requestStatus(this.requestStatus)
                .createdAt(this.createdAt)
                .updatedAt(this.updatedAt)
                .build();
    }
}
