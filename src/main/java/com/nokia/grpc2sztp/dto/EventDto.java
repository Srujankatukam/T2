package com.nokia.grpc2sztp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.nokia.grpc2sztp.entity.EventEntity;

import java.time.LocalDateTime;

/**
 * DTO for Event API requests and responses
 * 
 * Used to transfer event data between the API layer and client,
 * ensuring clean separation from the internal entity representation.
 */
public class EventDto {
    
    private Long id;
    
    @JsonProperty("event_name")
    private String eventName;
    
    @JsonProperty("triggered_by")
    private String triggeredBy;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;
    
    private String result;
    
    @JsonProperty("system_impact")
    private String systemImpact;
    
    // Constructors
    
    public EventDto() {}
    
    public EventDto(Long id, String eventName, String triggeredBy, LocalDateTime timestamp, 
                    String result, String systemImpact) {
        this.id = id;
        this.eventName = eventName;
        this.triggeredBy = triggeredBy;
        this.timestamp = timestamp;
        this.result = result;
        this.systemImpact = systemImpact;
    }
    
    /**
     * Convert an EventEntity to EventDto
     */
    public static EventDto fromEntity(EventEntity entity) {
        if (entity == null) {
            return null;
        }
        return new EventDto(
            entity.getId(),
            entity.getEventName(),
            entity.getTriggeredBy(),
            entity.getTimestamp(),
            entity.getResult(),
            entity.getSystemImpact()
        );
    }
    
    /**
     * Convert this DTO to an EventEntity
     */
    public EventEntity toEntity() {
        EventEntity entity = new EventEntity();
        entity.setId(this.id);
        entity.setEventName(this.eventName);
        entity.setTriggeredBy(this.triggeredBy);
        entity.setTimestamp(this.timestamp);
        entity.setResult(this.result);
        entity.setSystemImpact(this.systemImpact);
        return entity;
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
        return "EventDto{" +
                "id=" + id +
                ", eventName='" + eventName + '\'' +
                ", triggeredBy='" + triggeredBy + '\'' +
                ", timestamp=" + timestamp +
                ", result='" + result + '\'' +
                ", systemImpact='" + systemImpact + '\'' +
                '}';
    }
}
