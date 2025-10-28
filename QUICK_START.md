# User Activity Tracking - Quick Start Guide

## 🚀 Start the Application

```bash
# Make gradlew executable (if needed)
chmod +x gradlew

# Build and run
./gradlew bootRun
```

**Expected Output:**
```
╔═══════════════════════════════════════════════════════════════════════╗
║              gRPC2SZTP Application Started Successfully               ║
╚═══════════════════════════════════════════════════════════════════════╝

🚀 gRPC Server:
   - Port: 9090
   - Services: LoginService, OwnershipVoucherService

🌐 REST API Server:
   - Port: 8080
   - Endpoints:
     • GET  /user/activity           - List all events (with filters)
     • POST /user/activity           - Record new event
     • GET  /user/activity/health    - Health check
```

## ✅ Test the Feature

### 1. Health Check
```bash
curl http://localhost:8080/user/activity/health
```

**Expected Response:**
```json
{
  "status": "UP",
  "service": "User Activity Tracking",
  "timestamp": "2025-10-28T..."
}
```

### 2. View All Events
```bash
curl http://localhost:8080/user/activity
```

**Expected Response:**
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
      "system_impact": "Application started successfully..."
    },
    // ... more events
  ]
}
```

### 3. Filter Events by User
```bash
curl "http://localhost:8080/user/activity?triggered_by=admin@nokia.com"
```

### 4. Filter Events by Name
```bash
curl "http://localhost:8080/user/activity?event_name=User+Login"
```

### 5. Filter by Date Range
```bash
curl "http://localhost:8080/user/activity?from=2025-10-01T00:00:00&to=2025-10-28T23:59:59"
```

### 6. Record a New Event
```bash
curl -X POST http://localhost:8080/user/activity \
  -H "Content-Type: application/json" \
  -d '{
    "event_name": "Test Event",
    "triggered_by": "test-user",
    "result": "SUCCESS",
    "system_impact": "Successfully tested the API"
  }'
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Event recorded successfully",
  "event": {
    "id": 6,
    "event_name": "Test Event",
    "triggered_by": "test-user",
    "timestamp": "2025-10-28T...",
    "result": "SUCCESS",
    "system_impact": "Successfully tested the API"
  }
}
```

### 7. Verify Automatic Event Tracking
```bash
# Call the health endpoint
curl http://localhost:8080/user/activity/health

# Then check if it was automatically logged
curl http://localhost:8080/user/activity

# Look for an event like:
# "event_name": "GET /user/activity/health"
# "triggered_by": "api-user"
# "result": "SUCCESS"
```

## 🗄️ View Database Directly

1. Open browser: **http://localhost:8080/h2-console**
2. Enter connection details:
   - **JDBC URL**: `jdbc:h2:mem:grpc2sztp`
   - **Username**: `sa`
   - **Password**: (leave empty)
3. Click "Connect"
4. Run SQL query:
```sql
SELECT * FROM event_table ORDER BY timestamp DESC;
```

## 📊 Sample Queries

### Count Events by User
```sql
SELECT triggered_by, COUNT(*) as event_count 
FROM event_table 
GROUP BY triggered_by 
ORDER BY event_count DESC;
```

### Find Failed Events
```sql
SELECT * FROM event_table 
WHERE result = 'FAILURE' 
ORDER BY timestamp DESC;
```

### Events from Last Hour
```sql
SELECT * FROM event_table 
WHERE timestamp > DATEADD('HOUR', -1, CURRENT_TIMESTAMP())
ORDER BY timestamp DESC;
```

## 🧪 Run Tests

```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests EventServiceTest
./gradlew test --tests EventControllerTest

# Run with verbose output
./gradlew test --info
```

## 🔍 Troubleshooting

### Port Already in Use
If port 8080 is already in use, set a different port:
```bash
SERVER_PORT=8081 ./gradlew bootRun
```

### Build Fails
```bash
# Clean and rebuild
./gradlew clean build

# Check Java version (requires Java 17+)
java -version
```

### No Events Showing
- Check that the application started successfully
- Verify H2 database is running (check logs)
- Call an API endpoint to trigger automatic event tracking

### Events Not Being Auto-Tracked
- Ensure AOP is enabled (check logs for "EventTrackingAspect")
- Verify endpoints have proper Spring annotations
- Check application logs for any AOP-related errors

## 📚 Additional Documentation

- **API_EXAMPLES.md** - Complete API documentation with examples
- **USER_ACTIVITY_TRACKING_IMPLEMENTATION.md** - Full implementation details
- **src/test/** - Test files with usage examples

## 🎯 Quick Validation Checklist

- [ ] Application starts without errors
- [ ] Health endpoint responds
- [ ] Can view all events
- [ ] Can filter events by user
- [ ] Can filter events by date
- [ ] Can manually record a new event
- [ ] Automatic tracking works (events created when calling API)
- [ ] H2 console accessible
- [ ] Database shows events in event_table

## 🎉 Success!

If all the above works, your User Activity Tracking feature is fully operational!

**What's Happening:**
- Every API call is automatically logged to the database
- You can query events via REST API with flexible filtering
- All events are stored with timestamp, user, result, and impact
- The system tracks both successful and failed operations

## 🔧 Next Steps

1. **Customize User Identification**: Update `EventTrackingAspect.getUserIdentifier()` to extract real user info
2. **Add Pagination**: Implement paging for large event lists
3. **Switch Database**: Move from H2 to PostgreSQL/MySQL for production
4. **Add Authentication**: Secure the API endpoints
5. **Event Analytics**: Create dashboard for event visualization

---

**Need Help?** Check the detailed implementation guide or test files for examples.
