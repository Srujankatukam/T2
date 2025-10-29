package com.nokia.grpc2sztp.repository;

import com.nokia.grpc2sztp.entity.CertificateUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for CertificateUsage entity
 * 
 * Provides database operations for the certificate_usage table including:
 * - Basic CRUD operations (inherited from JpaRepository)
 * - Custom query methods for finding certificate usage records
 */
@Repository
public interface CertificateUsageRepository extends JpaRepository<CertificateUsage, Long> {
    
    /**
     * Find a certificate usage record by certificate serial number and customer code
     * Useful for updating existing records
     * 
     * @param certificateSerialNumber the certificate serial number
     * @param customerCode the customer code
     * @return Optional containing the certificate usage if found
     */
    Optional<CertificateUsage> findByCertificateSerialNumberAndCustomerCode(
            String certificateSerialNumber, 
            String customerCode
    );
    
    /**
     * Find all certificate usage records by certificate serial number
     * 
     * @param certificateSerialNumber the certificate serial number
     * @return list of certificate usage records
     */
    List<CertificateUsage> findByCertificateSerialNumber(String certificateSerialNumber);
    
    /**
     * Find all certificate usage records by customer code
     * 
     * @param customerCode the customer code
     * @return list of certificate usage records
     */
    List<CertificateUsage> findByCustomerCode(String customerCode);
    
    /**
     * Find all certificate usage records by request status
     * 
     * @param requestStatus the request status (e.g., SUCCESS, FAILED, PENDING)
     * @return list of certificate usage records
     */
    List<CertificateUsage> findByRequestStatus(String requestStatus);
    
    /**
     * Find all certificate usage records ordered by last used date descending
     * 
     * @return list of all certificate usage records sorted by most recently used
     */
    List<CertificateUsage> findAllByOrderByLastUsedDateDesc();
    
    /**
     * Find certificate usage records within a date range
     * 
     * @param startDate start of the date range
     * @param endDate end of the date range
     * @return list of certificate usage records
     */
    List<CertificateUsage> findByLastUsedDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Custom query to find records with multiple optional filters
     * 
     * @param certificateSerialNumber optional filter by certificate serial number
     * @param customerCode optional filter by customer code
     * @param requestStatus optional filter by request status
     * @param startDate optional filter by start date
     * @param endDate optional filter by end date
     * @return list of certificate usage records matching all provided criteria
     */
    @Query("SELECT c FROM CertificateUsage c WHERE " +
           "(:certificateSerialNumber IS NULL OR c.certificateSerialNumber = :certificateSerialNumber) AND " +
           "(:customerCode IS NULL OR c.customerCode = :customerCode) AND " +
           "(:requestStatus IS NULL OR c.requestStatus = :requestStatus) AND " +
           "(:startDate IS NULL OR c.lastUsedDate >= :startDate) AND " +
           "(:endDate IS NULL OR c.lastUsedDate <= :endDate) " +
           "ORDER BY c.lastUsedDate DESC")
    List<CertificateUsage> findByFilters(
            @Param("certificateSerialNumber") String certificateSerialNumber,
            @Param("customerCode") String customerCode,
            @Param("requestStatus") String requestStatus,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
