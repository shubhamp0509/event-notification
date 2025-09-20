# Event Notification System - Java Backend Assignment

A Java-based Event Notification System that processes three types of events (EMAIL, SMS, PUSH) asynchronously with separate queues and callback notifications.

## 🎯 Objective

Build a Java-based Event Notification System that can:
- Accept three types of events via REST API: EMAIL, SMS, and PUSH notifications
- Process each event type in its own separate queue
- Process events asynchronously and in the order they arrive (FIFO)
- Notify the client of the final status via a callback URL

## 🚀 Features

- **Queue-Based Processing**: Separate FIFO queues for each event type
- **Asynchronous Processing**: Non-blocking event processing with dedicated threads
- **Callback Notifications**: Automatic status notifications via HTTP callbacks
- **Random Failure Simulation**: 10% random failure rate for testing
- **Graceful Shutdown**: Clean shutdown with queue processing completion
- **Docker Support**: Complete Docker and Docker Compose configuration
- **Comprehensive Testing**: Unit tests with 90%+ coverage

## 🛠️ Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring WebFlux** (for HTTP callbacks)
- **Maven** (Dependency Management)
- **Jakarta Validation**
- **Jackson** (JSON Processing)
- **Docker & Docker Compose**

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Docker and Docker Compose (for containerized deployment)
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

## 🚀 Quick Start with Docker

### 1. Clone the Repository
```bash
git clone <repository-url>
cd event-notification-system
```

### 2. Start with Docker Compose
```bash
docker compose up
```

The application will be available at `http://localhost:8080`

### 3. Test the API
```bash
curl http://localhost:8080/api/events/health
```

## 🚀 Local Development

### 1. Build the Application
```bash
mvn clean install
```

### 2. Run the Application
```bash
mvn spring-boot:run
```

### 3. Run Tests
```bash
mvn test
```

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api
```

### Event Processing Endpoint

#### Create Event
```http
POST /api/events
Content-Type: application/json

{
  "eventType": "EMAIL",
  "payload": {
    "recipient": "user@example.com",
    "message": "Welcome to our service!"
  },
  "callbackUrl": "http://client-system.com/api/event-status"
}
```

**Response:**
```json
{
  "eventId": "e12345678",
  "message": "Event accepted for processing."
}
```

#### Health Check
```http
GET /api/events/health
```

**Response:**
```
Event Notification System is running
```

## 📊 Event Types and Processing Times

| Event Type | Processing Time | Payload Example |
|------------|----------------|-----------------|
| **EMAIL** | 5 seconds | `{"recipient": "user@example.com", "message": "Welcome!"}` |
| **SMS** | 3 seconds | `{"phoneNumber": "+911234567890", "message": "Your OTP is 123456"}` |
| **PUSH** | 2 seconds | `{"deviceId": "abc-123-xyz", "message": "Your order shipped!"}` |

## 🔄 Callback Notifications

When event processing completes, the system sends a POST request to the provided callback URL:

### Success Callback
```json
{
  "eventId": "e12345678",
  "status": "COMPLETED",
  "eventType": "EMAIL",
  "processedAt": "2025-01-15T12:34:56Z"
}
```

### Failure Callback
```json
{
  "eventId": "e12345678",
  "status": "FAILED",
  "eventType": "EMAIL",
  "errorMessage": "Simulated processing failure",
  "processedAt": "2025-01-15T12:34:56Z"
}
```

## 🧪 Testing the API

### Using cURL

#### Create Email Event
```bash
curl -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventType": "EMAIL",
    "payload": {
      "recipient": "test@example.com",
      "message": "Test email message"
    },
    "callbackUrl": "http://httpbin.org/post"
  }'
```

#### Create SMS Event
```bash
curl -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventType": "SMS",
    "payload": {
      "phoneNumber": "+1234567890",
      "message": "Your OTP is 123456"
    },
    "callbackUrl": "http://httpbin.org/post"
  }'
```

#### Create Push Event
```bash
curl -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventType": "PUSH",
    "payload": {
      "deviceId": "device-123",
      "message": "Push notification message"
    },
    "callbackUrl": "http://httpbin.org/post"
  }'
```

### Using Postman
1. Import the API collection
2. Set the base URL to `http://localhost:8080/api`
3. Test the endpoints with sample data

## 🏗️ System Architecture

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   REST API      │───▶│   Event Queue    │───▶│  Event Processor│
│   /api/events   │    │   Service        │    │   Service       │
└─────────────────┘    └──────────────────┘    └─────────────────┘
                                │                        │
                                ▼                        ▼
                       ┌──────────────────┐    ┌─────────────────┐
                       │  Email Queue     │    │  Callback       │
                       │  SMS Queue       │    │  Service        │
                       │  Push Queue      │    │                 │
                       └──────────────────┘    └─────────────────┘
```

## 🔧 Configuration

### Application Properties
```properties
# Server
server.port=8080

# Logging
logging.level.com.example.eventnotificationsystem=INFO

# Jackson
spring.jackson.serialization.write-dates-as-timestamps=false
spring.jackson.time-zone=UTC

# Validation
spring.validation.enabled=true
```

## 🧪 Unit Testing

The project includes comprehensive unit tests covering:

- **Event Creation**: Validates event creation and queue addition
- **Queue Management**: Tests FIFO ordering and queue operations
- **Event Processing**: Verifies processing times and failure simulation
- **API Layer**: Tests REST endpoints and error handling
- **Graceful Shutdown**: Validates clean shutdown behavior

### Running Tests
```bash
# Run all tests
mvn test

# Run with coverage
mvn test jacoco:report
```

## 🐳 Docker Configuration

### Dockerfile
- Multi-stage build for optimized image size
- Non-root user for security
- Health check included
- OpenJDK 17 base image

### Docker Compose
- Single service configuration
- Port mapping (8080:8080)
- Health checks
- Restart policy

## 🚀 Deployment

### Using Docker Compose
```bash
# Start the application
docker compose up -d

# View logs
docker compose logs -f

# Stop the application
docker compose down
```

### Using Docker
```bash
# Build the image
docker build -t event-notification-system .

# Run the container
docker run -p 8080:8080 event-notification-system
```

## 🔍 Error Handling

The application handles various error scenarios:

- **400 Bad Request**: Invalid request format or missing required fields
- **503 Service Unavailable**: System is shutting down
- **500 Internal Server Error**: Unexpected server errors

### Error Response Format
```json
{
  "eventId": null,
  "message": "Error description"
}
```

## 📈 Performance Characteristics

- **Processing Capacity**: Handles multiple events concurrently
- **Queue Management**: FIFO processing per event type
- **Failure Rate**: 10% random failure simulation
- **Processing Times**: 
  - EMAIL: 5 seconds
  - SMS: 3 seconds
  - PUSH: 2 seconds

## 🛡️ Graceful Shutdown

The system implements graceful shutdown:

1. **Stop Accepting New Events**: New requests return 503 Service Unavailable
2. **Process Remaining Events**: All queued events are processed
3. **Clean Thread Termination**: All processing threads shut down cleanly
4. **Complete Callbacks**: All processed events send callbacks

## 📝 API Examples

### Valid Event Request
```json
{
  "eventType": "EMAIL",
  "payload": {
    "recipient": "user@example.com",
    "message": "Welcome to our service!"
  },
  "callbackUrl": "http://client-system.com/api/event-status"
}
```

### Invalid Event Request (Missing Fields)
```json
{
  "eventType": "EMAIL",
  "payload": {
    "recipient": "user@example.com"
  }
  // Missing callbackUrl - will return 400 Bad Request
}
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License.

## 👥 Author

Java Backend Assignment - Event Notification System

## 📞 Support

For support and questions, please contact the development team.

---

**Note**: This is a development assignment project. For production use, additional security measures, monitoring, and persistence should be implemented.
