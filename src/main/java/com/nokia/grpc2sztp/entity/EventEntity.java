package com.nokia.grpc2sztp.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity class representing the event_table for User Activity Tracking
 * 
 * This entity tracks all user activities and system events, including:
 * - API endpoint invocations
 * - System processes and background jobs
 * - User interactions with the system
 */
@Entity
@Table(name = "event_table", indexes = {
    @Index(name = "idx_triggered_by", columnList = "triggered_by"),
    @Index(name = "idx_event_name", columnList = "event_name"),
    @Index(name = "idx_timestamp", columnList = "timestamp")
})
public class EventEntity {
    
    /**
     * Primary key - auto-generated ID for each event
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Short description of what happened (e.g., "User Login", "API Call", "Data Export")
     */
    @Column(name = "event_name", nullable = false, length = 255)
    private String eventName;
    
    /**
     * User or system component that triggered the event (e.g., "admin@nokia.com", "scheduler-service")
     */
    @Column(name = "triggered_by", nullable = false, length = 255)
    private String triggeredBy;
    
    /**
     * Exact date and time when the event occurred
     */
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;
    
    /**
     * Outcome of the event (e.g., "SUCCESS", "FAILURE", "PARTIAL_SUCCESS")
     */
    @Column(name = "result", length = 50)
    private String result;
    
    /**
     * Notes on which system parts were affected (e.g., "Updated 5 records in user_table")
     */
    @Column(name = "system_impact", length = 1000)
    private String systemImpact;
    
    // Constructors
    
    public EventEntity() {
        this.timestamp = LocalDateTime.now();
    }
    
    public EventEntity(String eventName, String triggeredBy) {
        this();
        this.eventName = eventName;
        this.triggeredBy = triggeredBy;
    }
    
    public EventEntity(String eventName, String triggeredBy, String result) {
        this(eventName, triggeredBy);
        this.result = result;
    }
    
    public EventEntity(String eventName, String triggeredBy, String result, String systemImpact) {
        this(eventName, triggeredBy, result);
        this.systemImpact = systemImpact;
    }
    
    // Getters and Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getEventName() {
        return eventName;
    }
    
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }
    
    public String getTriggeredBy() {
        return triggeredBy;
    }
    
    public void setTriggeredBy(String triggeredBy) {
        this.triggeredBy = triggeredBy;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getResult() {
        return result;
    }
    
    public void setResult(String result) {
        this.result = result;
    }
    
    public String getSystemImpact() {
        return systemImpact;
    }
    
    public void setSystemImpact(String systemImpact) {
        this.systemImpact = systemImpact;
    }
    
    @Override
    public String toString() {
        return "EventEntity{" +
                "id=" + id +
                ", eventName='" + eventName + '\'' +
                ", triggeredBy='" + triggeredBy + '\'' +
                ", timestamp=" + timestamp +
                ", result='" + result + '\'' +
                ", systemImpact='" + systemImpact + '\'' +
                '}';
    }
}
