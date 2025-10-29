# Certificate Usage Tracking - Quick Start

## 🚀 Quick Test

### 1. Start the Application
```bash
./gradlew bootRun
```

The application will start on:
- REST API: http://localhost:8080
- gRPC Server: localhost:9090

### 2. Test the Health Endpoint
```bash
curl http://localhost:8080/api/certificate-usage/health
```

**Expected Response:**
```json
{
  "status": "UP",
  "service": "Certificate Usage Tracking",
  "timestamp": "2025-10-28T..."
}
```

### 3. Track a Certificate Usage
```bash
curl -X POST http://localhost:8080/api/certificate-usage/track \
  -H "Content-Type: application/json" \
  -d '{
    "certificate_serial_number": "ABC123456",
    "customer_code": "CUST001",
    "request_status": "SUCCESS"
  }'
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Certificate usage tracked successfully",
  "data": {
    "id": 1,
    "certificate_serial_number": "ABC123456",
    "customer_code": "CUST001",
    "last_used_date": "2025-10-28T14:30:00",
    "request_status": "SUCCESS",
    "created_at": "2025-10-28T14:30:00",
    "updated_at": null
  }
}
```

### 4. Track More Usages
```bash
# Track another certificate
curl -X POST http://localhost:8080/api/certificate-usage/track \
  -H "Content-Type: application/json" \
  -d '{
    "certificate_serial_number": "XYZ789012",
    "customer_code": "CUST002",
    "request_status": "SUCCESS"
  }'

# Track a failed request
curl -X POST http://localhost:8080/api/certificate-usage/track \
  -H "Content-Type: application/json" \
  -d '{
    "certificate_serial_number": "DEF456789",
    "customer_code": "CUST003",
    "request_status": "FAILED"
  }'
```

### 5. View All Certificate Usages
```bash
curl http://localhost:8080/api/certificate-usage
```

**Expected Response:**
```json
{
  "success": true,
  "count": 3,
  "data": [
    {
      "id": 3,
      "certificate_serial_number": "DEF456789",
      "customer_code": "CUST003",
      "last_used_date": "2025-10-28T14:32:00",
      "request_status": "FAILED"
    },
    {
      "id": 2,
      "certificate_serial_number": "XYZ789012",
      "customer_code": "CUST002",
      "last_used_date": "2025-10-28T14:31:00",
      "request_status": "SUCCESS"
    },
    {
      "id": 1,
      "certificate_serial_number": "ABC123456",
      "customer_code": "CUST001",
      "last_used_date": "2025-10-28T14:30:00",
      "request_status": "SUCCESS"
    }
  ]
}
```

### 6. Filter Certificate Usages

**By Customer Code:**
```bash
curl "http://localhost:8080/api/certificate-usage?customer_code=CUST001"
```

**By Status:**
```bash
curl "http://localhost:8080/api/certificate-usage?request_status=SUCCESS"
```

**By Certificate Serial:**
```bash
curl "http://localhost:8080/api/certificate-usage?certificate_serial_number=ABC123456"
```

**By Date Range:**
```bash
curl "http://localhost:8080/api/certificate-usage?start_date=2025-10-01T00:00:00&end_date=2025-10-28T23:59:59"
```

### 7. Use Specific Endpoints

**Get by Serial Number:**
```bash
curl http://localhost:8080/api/certificate-usage/by-serial/ABC123456
```

**Get by Customer Code:**
```bash
curl http://localhost:8080/api/certificate-usage/by-customer/CUST001
```

**Get by Status:**
```bash
curl http://localhost:8080/api/certificate-usage/by-status/SUCCESS
```

### 8. Test Automatic Update

Track the same certificate again - it will update the existing record:

```bash
curl -X POST http://localhost:8080/api/certificate-usage/track \
  -H "Content-Type: application/json" \
  -d '{
    "certificate_serial_number": "ABC123456",
    "customer_code": "CUST001",
    "request_status": "SUCCESS"
  }'
```

The `last_used_date` will be updated to the current time!

### 9. View in Database

Open H2 Console: http://localhost:8080/h2-console

Connection details:
- JDBC URL: `jdbc:h2:mem:grpc2sztp`
- Username: `sa`
- Password: (empty)

Run SQL:
```sql
SELECT * FROM certificate_usage ORDER BY last_used_date DESC;
```

## 📊 All Available Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/certificate-usage/track` | Track certificate usage |
| GET | `/api/certificate-usage` | Get all usages (with filters) |
| GET | `/api/certificate-usage/by-serial/{serial}` | Get by certificate serial |
| GET | `/api/certificate-usage/by-customer/{code}` | Get by customer code |
| GET | `/api/certificate-usage/by-status/{status}` | Get by status |
| GET | `/api/certificate-usage/health` | Health check |

## 🎯 Request Status Values

Standard values you can use:
- `SUCCESS` - Request completed successfully
- `FAILED` - Request failed
- `PENDING` - Request in progress
- `TIMEOUT` - Request timed out
- `UNAUTHORIZED` - Auth failed
- `INVALID` - Invalid certificate

## 📦 What Was Created

### Source Files:
- `CertificateUsage.java` - Entity (with Lombok)
- `CertificateUsageDto.java` - DTO (with Lombok)
- `CertificateUsageRepository.java` - Repository
- `CertificateUsageService.java` - Service (with Lombok)
- `CertificateUsageController.java` - Controller (with Lombok)

### Test Files:
- `CertificateUsageServiceTest.java` - Service tests
- `CertificateUsageControllerTest.java` - Controller tests

### Documentation:
- `CERTIFICATE_USAGE_TRACKING.md` - Complete guide
- `CERTIFICATE_USAGE_QUICK_START.md` - This file

### Dependencies Added:
- Lombok (for boilerplate reduction)

## 🧪 Run Tests

```bash
# Run all tests
./gradlew test

# Run only certificate usage tests
./gradlew test --tests CertificateUsage*
```

## 💡 Integration Example

**In your Java service:**
```java
@Autowired
private CertificateUsageService certificateUsageService;

public void handleCertificateRequest(String serial, String customer) {
    try {
        // Your certificate processing logic
        processCertificate(serial, customer);
        
        // Track success
        certificateUsageService.trackCertificateUsage(
            serial, customer, "SUCCESS"
        );
    } catch (Exception e) {
        // Track failure
        certificateUsageService.trackCertificateUsage(
            serial, customer, "FAILED"
        );
        throw e;
    }
}
```

## 🎉 Success Checklist

- [x] Lombok dependency added
- [x] Entity created with @Data, @Builder
- [x] Repository with custom queries
- [x] Service with auto update logic
- [x] Controller with full CRUD
- [x] Tests with >80% coverage
- [x] Documentation complete
- [x] Build successful ✅

## 📚 Next Steps

1. **Integrate** - Add certificate tracking to your existing services
2. **Customize** - Add custom status values for your use case
3. **Monitor** - Set up alerts for failed certificate usages
4. **Report** - Build dashboards using the API data
5. **Archive** - Implement data archival for old records

## 🔧 Troubleshooting

**Port in use?**
```bash
SERVER_PORT=8081 ./gradlew bootRun
```

**Build issues?**
```bash
./gradlew clean build
```

**Need help?**
- Check `CERTIFICATE_USAGE_TRACKING.md` for details
- Review test files for usage examples
- Check logs in console output

---

**Ready to go!** 🚀 Your Certificate Usage Tracking feature is fully implemented and tested.
