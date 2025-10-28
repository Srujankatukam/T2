# User Activity Tracking API - Examples

This document provides examples and usage instructions for the User Activity Tracking feature.

## Overview

The User Activity Tracking feature provides a comprehensive event logging system that automatically tracks all API calls and allows manual event recording. All events are stored in the `event_table` database.

## Database Schema

### event_table

| Column | Type | Description |
|--------|------|-------------|
| id | Long | Primary key, auto-generated |
| event_name | String | Short description of the event |
| triggered_by | String | User or system component that triggered it |
| timestamp | LocalDateTime | When the event occurred |
| result | String | Outcome (e.g., SUCCESS, FAILURE) |
| system_impact | String | Notes on affected system parts |

## API Endpoints

### 1. GET /user/activity - List All Events

Retrieve all events with optional filtering.

#### Request (No Filters)

```bash
curl -X GET http://localhost:8080/user/activity
```

#### Request (With Filters)

```bash
# Filter by user
curl -X GET "http://localhost:8080/user/activity?triggered_by=admin@nokia.com"

# Filter by event name
curl -X GET "http://localhost:8080/user/activity?event_name=User+Login"

# Filter by date range
curl -X GET "http://localhost:8080/user/activity?from=2025-10-01T00:00:00&to=2025-10-28T23:59:59"

# Combine multiple filters
curl -X GET "http://localhost:8080/user/activity?triggered_by=admin@nokia.com&event_name=User+Login&from=2025-10-01T00:00:00"
```

#### Query Parameters

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| triggered_by | String | No | Filter by user or component |
| event_name | String | No | Filter by event name |
| from | DateTime (ISO) | No | Start of date range |
| to | DateTime (ISO) | No | End of date range |

#### Response Example

```json
{
  "success": true,
  "count": 5,
  "events": [
    {
      "id": 1,
      "event_name": "System Startup",
      "triggered_by": "system",
      "timestamp": "2025-10-28T10:30:00",
      "result": "SUCCESS",
      "system_impact": "Application started successfully with gRPC and REST servers"
    },
    {
      "id": 2,
      "event_name": "User Login",
      "triggered_by": "admin@nokia.com",
      "timestamp": "2025-10-28T10:31:15",
      "result": "SUCCESS",
      "system_impact": "User authenticated via gRPC LoginService"
    },
    {
      "id": 3,
      "event_name": "Ownership Voucher Request",
      "triggered_by": "admin@nokia.com",
      "timestamp": "2025-10-28T10:32:45",
      "result": "SUCCESS",
      "system_impact": "Retrieved ownership voucher for device SN123456"
    },
    {
      "id": 4,
      "event_name": "API Health Check",
      "triggered_by": "monitoring-system",
      "timestamp": "2025-10-28T10:33:00",
      "result": "SUCCESS",
      "system_impact": "All services operational"
    },
    {
      "id": 5,
      "event_name": "Database Connection",
      "triggered_by": "system",
      "timestamp": "2025-10-28T10:33:30",
      "result": "SUCCESS",
      "system_impact": "Connected to H2 in-memory database"
    }
  ]
}
```

### 2. POST /user/activity - Record New Event

Manually record a new event (useful for testing or custom integrations).

#### Request

```bash
curl -X POST http://localhost:8080/user/activity \
  -H "Content-Type: application/json" \
  -d '{
    "event_name": "Manual Data Export",
    "triggered_by": "admin@nokia.com",
    "result": "SUCCESS",
    "system_impact": "Exported 150 records to CSV file"
  }'
```

#### Request Body

```json
{
  "event_name": "Manual Data Export",
  "triggered_by": "admin@nokia.com",
  "result": "SUCCESS",
  "system_impact": "Exported 150 records to CSV file"
}
```

#### Response Example

```json
{
  "success": true,
  "message": "Event recorded successfully",
  "event": {
    "id": 6,
    "event_name": "Manual Data Export",
    "triggered_by": "admin@nokia.com",
    "timestamp": "2025-10-28T11:00:00",
    "result": "SUCCESS",
    "system_impact": "Exported 150 records to CSV file"
  }
}
```

### 3. GET /user/activity/health - Health Check

Check if the User Activity Tracking service is operational.

#### Request

```bash
curl -X GET http://localhost:8080/user/activity/health
```

#### Response Example

```json
{
  "status": "UP",
  "service": "User Activity Tracking",
  "timestamp": "2025-10-28T11:05:00"
}
```

## Automatic Event Tracking

The system automatically tracks all REST API endpoint calls using AOP (Aspect-Oriented Programming). When any API endpoint is called, an event is automatically recorded with:

- **event_name**: HTTP method + endpoint path (e.g., "GET /user/activity")
- **triggered_by**: User identifier (extracted from security context or defaults to "api-user")
- **result**: SUCCESS or FAILURE
- **system_impact**: Details about the endpoint execution

### Example Auto-Tracked Events

```json
{
  "event_name": "GET /user/activity",
  "triggered_by": "api-user",
  "result": "SUCCESS",
  "system_impact": "API endpoint EventController.getEvents(..) executed successfully"
}
```

## Integration Examples

### JavaScript (Fetch API)

```javascript
// Get all events
fetch('http://localhost:8080/user/activity')
  .then(response => response.json())
  .then(data => console.log(data));

// Get filtered events
fetch('http://localhost:8080/user/activity?triggered_by=admin@nokia.com')
  .then(response => response.json())
  .then(data => console.log(data));

// Record a new event
fetch('http://localhost:8080/user/activity', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
  },
  body: JSON.stringify({
    event_name: 'User Action',
    triggered_by: 'user@example.com',
    result: 'SUCCESS',
    system_impact: 'Completed user action'
  })
})
  .then(response => response.json())
  .then(data => console.log(data));
```

### Python (Requests)

```python
import requests
from datetime import datetime

# Get all events
response = requests.get('http://localhost:8080/user/activity')
print(response.json())

# Get filtered events
params = {
    'triggered_by': 'admin@nokia.com',
    'from': '2025-10-01T00:00:00',
    'to': '2025-10-28T23:59:59'
}
response = requests.get('http://localhost:8080/user/activity', params=params)
print(response.json())

# Record a new event
event_data = {
    'event_name': 'Python Script Execution',
    'triggered_by': 'automation-script',
    'result': 'SUCCESS',
    'system_impact': 'Processed 100 records'
}
response = requests.post('http://localhost:8080/user/activity', json=event_data)
print(response.json())
```

### Java (Spring RestTemplate)

```java
RestTemplate restTemplate = new RestTemplate();

// Get all events
String url = "http://localhost:8080/user/activity";
ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
System.out.println(response.getBody());

// Record a new event
EventDto event = new EventDto();
event.setEventName("Java Service Call");
event.setTriggeredBy("backend-service");
event.setResult("SUCCESS");
event.setSystemImpact("Synchronized data with external system");

ResponseEntity<Map> postResponse = restTemplate.postForEntity(url, event, Map.class);
System.out.println(postResponse.getBody());
```

## Database Access

You can directly query the database using the H2 Console:

1. Open browser: http://localhost:8080/h2-console
2. Use credentials:
   - JDBC URL: `jdbc:h2:mem:grpc2sztp`
   - Username: `sa`
   - Password: (empty)

### SQL Queries

```sql
-- Get all events
SELECT * FROM event_table ORDER BY timestamp DESC;

-- Get events by user
SELECT * FROM event_table WHERE triggered_by = 'admin@nokia.com';

-- Get failed events
SELECT * FROM event_table WHERE result = 'FAILURE';

-- Count events by user
SELECT triggered_by, COUNT(*) as event_count 
FROM event_table 
GROUP BY triggered_by;

-- Get events from last hour
SELECT * FROM event_table 
WHERE timestamp > DATEADD('HOUR', -1, CURRENT_TIMESTAMP());
```

## Event Result Values

Common values for the `result` field:

- **SUCCESS**: Operation completed successfully
- **FAILURE**: Operation failed
- **PARTIAL_SUCCESS**: Operation completed with some issues
- **UNAUTHORIZED**: Access denied
- **TIMEOUT**: Operation timed out
- **ERROR**: Generic error occurred

## Best Practices

1. **Use descriptive event names**: Make it clear what action occurred
2. **Include relevant user identifiers**: Help with auditing and debugging
3. **Provide system impact details**: Note what was affected by the event
4. **Use consistent result values**: Stick to the predefined result values
5. **Filter efficiently**: Use appropriate filters to reduce response size
6. **Monitor event volume**: Large numbers of events may impact performance

## Troubleshooting

### Events not being tracked automatically
- Verify AOP is enabled (`@EnableAspectJAutoProxy`)
- Check that controllers are annotated with `@RestController`
- Ensure methods have proper mapping annotations

### Database connection issues
- Verify H2 is configured correctly in application.properties
- Check that JPA is properly initialized
- Review application logs for errors

### Performance concerns
- Consider adding pagination to the GET endpoint for large datasets
- Implement archiving strategy for old events
- Add database indexes for frequently filtered columns
