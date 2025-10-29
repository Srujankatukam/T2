# Certificate Usage Tracking - Implementation Guide

## Overview

The **Certificate Usage Tracking** feature provides comprehensive tracking of certificate usage across your application. It records when certificates are used, tracks their serial numbers, associates them with customer codes, and logs the status of each request.

## Features

- ✅ Track certificate usage with automatic timestamping
- ✅ Record certificate serial numbers and customer codes
- ✅ Log request status (SUCCESS, FAILED, PENDING)
- ✅ Update existing records or create new ones automatically
- ✅ Query usage records with flexible filtering
- ✅ RESTful API endpoints for integration
- ✅ Lombok-based clean code with reduced boilerplate
- ✅ Comprehensive test coverage

## Database Schema

### `certificate_usage` Table

| Column | Type | Nullable | Description |
|--------|------|----------|-------------|
| id | BIGINT | No | Primary key (auto-generated) |
| certificate_serial_number | VARCHAR(255) | No | Certificate serial number |
| customer_code | VARCHAR(100) | No | Customer/organization code |
| last_used_date | TIMESTAMP | No | Last usage timestamp |
| request_status | VARCHAR(50) | No | Request status (SUCCESS, FAILED, PENDING) |
| created_at | TIMESTAMP | No | Record creation timestamp |
| updated_at | TIMESTAMP | Yes | Last update timestamp |

**Indexes:**
- `idx_certificate_serial` on `certificate_serial_number`
- `idx_customer_code` on `customer_code`
- `idx_last_used_date` on `last_used_date`

## Architecture

### Components

1. **CertificateUsage** (Entity)
   - JPA entity with Lombok annotations (`@Data`, `@Builder`, etc.)
   - Automatic timestamp management via `@PrePersist` and `@PreUpdate`

2. **CertificateUsageDto** (Data Transfer Object)
   - Clean API representation using Lombok
   - JSON field naming with `@JsonProperty`
   - Bidirectional entity/DTO conversion

3. **CertificateUsageRepository** (Repository)
   - Extends `JpaRepository<CertificateUsage, Long>`
   - Custom query methods for filtering
   - Complex filtering with `@Query` annotation

4. **CertificateUsageService** (Service)
   - Business logic for tracking and retrieving usage
   - Automatic create-or-update logic
   - Lombok `@RequiredArgsConstructor` for dependency injection

5. **CertificateUsageController** (REST Controller)
   - RESTful endpoints at `/api/certificate-usage`
   - Comprehensive error handling
   - Request validation

## API Endpoints

### 1. Track Certificate Usage

**POST** `/api/certificate-usage/track`

Creates a new certificate usage record or updates an existing one.

**Request Body:**
```json
{
  "certificate_serial_number": "ABC123456",
  "customer_code": "CUST001",
  "request_status": "SUCCESS"
}
```

**Response (201 Created):**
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

**Example:**
```bash
curl -X POST http://localhost:8080/api/certificate-usage/track \
  -H "Content-Type: application/json" \
  -d '{
    "certificate_serial_number": "ABC123456",
    "customer_code": "CUST001",
    "request_status": "SUCCESS"
  }'
```

### 2. Get All Certificate Usages

**GET** `/api/certificate-usage`

Retrieves all certificate usage records with optional filtering.

**Query Parameters (all optional):**
- `certificate_serial_number` - Filter by certificate serial
- `customer_code` - Filter by customer code
- `request_status` - Filter by status (SUCCESS, FAILED, PENDING)
- `start_date` - Start of date range (ISO 8601: `2025-10-01T00:00:00`)
- `end_date` - End of date range (ISO 8601: `2025-10-28T23:59:59`)

**Response (200 OK):**
```json
{
  "success": true,
  "count": 2,
  "data": [
    {
      "id": 2,
      "certificate_serial_number": "XYZ789012",
      "customer_code": "CUST002",
      "last_used_date": "2025-10-28T15:00:00",
      "request_status": "SUCCESS",
      "created_at": "2025-10-28T15:00:00",
      "updated_at": null
    },
    {
      "id": 1,
      "certificate_serial_number": "ABC123456",
      "customer_code": "CUST001",
      "last_used_date": "2025-10-28T14:30:00",
      "request_status": "SUCCESS",
      "created_at": "2025-10-28T14:30:00",
      "updated_at": null
    }
  ]
}
```

**Examples:**
```bash
# Get all records
curl http://localhost:8080/api/certificate-usage

# Filter by customer code
curl "http://localhost:8080/api/certificate-usage?customer_code=CUST001"

# Filter by status
curl "http://localhost:8080/api/certificate-usage?request_status=SUCCESS"

# Filter by date range
curl "http://localhost:8080/api/certificate-usage?start_date=2025-10-01T00:00:00&end_date=2025-10-28T23:59:59"

# Combine multiple filters
curl "http://localhost:8080/api/certificate-usage?customer_code=CUST001&request_status=SUCCESS"
```

### 3. Get by Certificate Serial Number

**GET** `/api/certificate-usage/by-serial/{serialNumber}`

Get all usage records for a specific certificate.

**Example:**
```bash
curl http://localhost:8080/api/certificate-usage/by-serial/ABC123456
```

### 4. Get by Customer Code

**GET** `/api/certificate-usage/by-customer/{customerCode}`

Get all usage records for a specific customer.

**Example:**
```bash
curl http://localhost:8080/api/certificate-usage/by-customer/CUST001
```

### 5. Get by Status

**GET** `/api/certificate-usage/by-status/{status}`

Get all usage records with a specific status.

**Example:**
```bash
curl http://localhost:8080/api/certificate-usage/by-status/SUCCESS
```

### 6. Health Check

**GET** `/api/certificate-usage/health`

Check if the certificate usage tracking service is operational.

**Example:**
```bash
curl http://localhost:8080/api/certificate-usage/health
```

## Usage Examples

### Java/Spring Integration

```java
@Autowired
private CertificateUsageService certificateUsageService;

public void processCertificateRequest(String serialNumber, String customerCode) {
    try {
        // Process your certificate logic here
        
        // Track successful usage
        certificateUsageService.trackCertificateUsage(
            serialNumber,
            customerCode,
            "SUCCESS"
        );
    } catch (Exception e) {
        // Track failed usage
        certificateUsageService.trackCertificateUsage(
            serialNumber,
            customerCode,
            "FAILED"
        );
        throw e;
    }
}
```

### Python Integration

```python
import requests
from datetime import datetime

# Track certificate usage
def track_certificate(serial_number, customer_code, status):
    url = "http://localhost:8080/api/certificate-usage/track"
    data = {
        "certificate_serial_number": serial_number,
        "customer_code": customer_code,
        "request_status": status
    }
    response = requests.post(url, json=data)
    return response.json()

# Get usage records
def get_usage_records(customer_code=None, status=None):
    url = "http://localhost:8080/api/certificate-usage"
    params = {}
    if customer_code:
        params['customer_code'] = customer_code
    if status:
        params['request_status'] = status
    
    response = requests.get(url, params=params)
    return response.json()

# Example usage
result = track_certificate("ABC123456", "CUST001", "SUCCESS")
print(f"Tracked: {result}")

records = get_usage_records(customer_code="CUST001")
print(f"Found {records['count']} records")
```

### JavaScript/Node.js Integration

```javascript
const axios = require('axios');

// Track certificate usage
async function trackCertificate(serialNumber, customerCode, status) {
    try {
        const response = await axios.post(
            'http://localhost:8080/api/certificate-usage/track',
            {
                certificate_serial_number: serialNumber,
                customer_code: customerCode,
                request_status: status
            }
        );
        return response.data;
    } catch (error) {
        console.error('Error tracking certificate:', error.message);
        throw error;
    }
}

// Get usage records with filters
async function getUsageRecords(filters = {}) {
    try {
        const response = await axios.get(
            'http://localhost:8080/api/certificate-usage',
            { params: filters }
        );
        return response.data;
    } catch (error) {
        console.error('Error fetching records:', error.message);
        throw error;
    }
}

// Example usage
(async () => {
    // Track usage
    const tracked = await trackCertificate('ABC123456', 'CUST001', 'SUCCESS');
    console.log('Tracked:', tracked);
    
    // Get records
    const records = await getUsageRecords({ customer_code: 'CUST001' });
    console.log(`Found ${records.count} records`);
})();
```

## Request Status Values

Standard status values (you can use custom values as needed):

- **SUCCESS** - Request completed successfully
- **FAILED** - Request failed with an error
- **PENDING** - Request is in progress
- **TIMEOUT** - Request timed out
- **UNAUTHORIZED** - Authentication/authorization failed
- **INVALID** - Invalid certificate or request

## Automatic Update Logic

The service implements smart create-or-update logic:

1. When tracking a certificate usage, the system checks if a record exists with the same:
   - Certificate serial number
   - Customer code

2. If a record exists:
   - Updates `last_used_date` to current time
   - Updates `request_status` to the new status
   - Sets `updated_at` timestamp

3. If no record exists:
   - Creates a new record with all provided information
   - Sets `created_at` timestamp automatically

This ensures you always have the latest usage information without duplicate records.

## Testing

### Run Tests

```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests CertificateUsageServiceTest
./gradlew test --tests CertificateUsageControllerTest
```

### Test Coverage

The implementation includes comprehensive tests for:
- ✅ Service layer (create, update, retrieve, filter)
- ✅ Controller layer (all endpoints)
- ✅ Validation logic
- ✅ Error handling

## Database Access

View certificate usage records directly in the H2 console:

1. Open: http://localhost:8080/h2-console
2. Connect with:
   - JDBC URL: `jdbc:h2:mem:grpc2sztp`
   - Username: `sa`
   - Password: (empty)

3. Run SQL queries:

```sql
-- View all records
SELECT * FROM certificate_usage ORDER BY last_used_date DESC;

-- Get usage by customer
SELECT * FROM certificate_usage WHERE customer_code = 'CUST001';

-- Get failed requests
SELECT * FROM certificate_usage WHERE request_status = 'FAILED';

-- Count usages by status
SELECT request_status, COUNT(*) as count 
FROM certificate_usage 
GROUP BY request_status;

-- Find certificates used multiple times
SELECT certificate_serial_number, customer_code, COUNT(*) as usage_count
FROM certificate_usage
GROUP BY certificate_serial_number, customer_code
HAVING COUNT(*) > 1;
```

## Lombok Benefits

This implementation leverages Lombok to reduce boilerplate:

- `@Data` - Auto-generates getters, setters, toString, equals, hashCode
- `@Builder` - Provides fluent builder pattern
- `@NoArgsConstructor` / `@AllArgsConstructor` - Constructor generation
- `@RequiredArgsConstructor` - DI constructor for final fields
- `@Slf4j` - Logger field generation

**Before Lombok (verbose):**
```java
private String certificateSerialNumber;

public String getCertificateSerialNumber() {
    return certificateSerialNumber;
}

public void setCertificateSerialNumber(String certificateSerialNumber) {
    this.certificateSerialNumber = certificateSerialNumber;
}
```

**With Lombok (concise):**
```java
@Data
public class CertificateUsage {
    private String certificateSerialNumber;
    // Getter, setter, toString, equals, hashCode auto-generated!
}
```

## Best Practices

1. **Always specify request status** - Use consistent status values across your application
2. **Track all certificate usages** - Both successful and failed attempts
3. **Use filters efficiently** - Leverage the filtering capabilities for reporting
4. **Monitor failed requests** - Regularly check for FAILED statuses
5. **Archive old records** - Consider implementing data archival for long-term storage
6. **Add custom status values** - Extend the status values based on your needs

## Troubleshooting

### Certificate usage not being tracked
- Verify the API is running on port 8080
- Check application logs for errors
- Ensure all required fields are provided in the request

### Duplicate records appearing
- This shouldn't happen - the service automatically updates existing records
- Check if certificate serial number and customer code are exact matches

### Performance issues with large datasets
- Ensure database indexes are created (automatic with JPA)
- Consider adding pagination to the GET endpoint
- Implement data archival strategy

## Future Enhancements

Potential improvements:

1. **Pagination** - Add page/size parameters for large result sets
2. **Statistics** - Endpoint for usage statistics and trends
3. **Alerts** - Notify on excessive failures or unusual patterns
4. **Certificate Expiry Tracking** - Add expiry date tracking
5. **Audit Trail** - Track who/when records are modified
6. **Export** - CSV/Excel export functionality
7. **Real-time Monitoring** - WebSocket for live usage monitoring

## Summary

The Certificate Usage Tracking feature provides:
- ✅ Comprehensive certificate usage logging
- ✅ RESTful API for easy integration
- ✅ Flexible querying and filtering
- ✅ Automatic create-or-update logic
- ✅ Clean, maintainable code with Lombok
- ✅ Production-ready with proper error handling
- ✅ Full test coverage

For more information, see the test files or API examples above.
