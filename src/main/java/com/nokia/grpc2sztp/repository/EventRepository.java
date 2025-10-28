package com.nokia.grpc2sztp.repository;

import com.nokia.grpc2sztp.entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for EventEntity
 * 
 * Provides database operations for the event_table including:
 * - Basic CRUD operations (inherited from JpaRepository)
 * - Custom query methods for filtering events
 */
@Repository
public interface EventRepository extends JpaRepository<EventEntity, Long> {
    
    /**
     * Find all events triggered by a specific user or system component
     * 
     * @param triggeredBy the user or component identifier
     * @return list of events matching the criteria
     */
    List<EventEntity> findByTriggeredBy(String triggeredBy);
    
    /**
     * Find all events with a specific event name
     * 
     * @param eventName the name of the event
     * @return list of events matching the criteria
     */
    List<EventEntity> findByEventName(String eventName);
    
    /**
     * Find all events within a date range
     * 
     * @param from start of the date range
     * @param to end of the date range
     * @return list of events matching the criteria
     */
    List<EventEntity> findByTimestampBetween(LocalDateTime from, LocalDateTime to);
    
    /**
     * Find all events ordered by timestamp descending (most recent first)
     * 
     * @return list of all events sorted by timestamp
     */
    List<EventEntity> findAllByOrderByTimestampDesc();
    
    /**
     * Custom query to filter events with multiple optional criteria
     * 
     * @param triggeredBy optional filter by triggeredBy
     * @param eventName optional filter by eventName
     * @param from optional filter by start date
     * @param to optional filter by end date
     * @return list of events matching all provided criteria
     */
    @Query("SELECT e FROM EventEntity e WHERE " +
           "(:triggeredBy IS NULL OR e.triggeredBy = :triggeredBy) AND " +
           "(:eventName IS NULL OR e.eventName = :eventName) AND " +
           "(:from IS NULL OR e.timestamp >= :from) AND " +
           "(:to IS NULL OR e.timestamp <= :to) " +
           "ORDER BY e.timestamp DESC")
    List<EventEntity> findByFilters(
        @Param("triggeredBy") String triggeredBy,
        @Param("eventName") String eventName,
        @Param("from") LocalDateTime from,
        @Param("to") LocalDateTime to
    );
}
