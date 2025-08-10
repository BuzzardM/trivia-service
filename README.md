# Trivia Service

A Spring Boot REST API service for managing trivia quiz questions and sessions, backed by the OpenTDB (Open Trivia Database) API and Redis for session storage.

## Features

- Fetch trivia questions from OpenTDB with customizable filters
- Session-based quiz management with Redis storage
- Answer validation and scoring
- Category browsing
- RESTful API with JSON responses

## Prerequisites

- Java 21
- Maven 3.6+
- Docker

## Quick Start

### 1. Start Redis

Using Docker Compose (recommended):
```bash
docker-compose up -d
```

### 2. Run the Application

```bash
# Build and run
./mvnw spring-boot:run

# Or build JAR and run
./mvnw clean package
java -jar target/trivia-service-1.0.0.jar
```

The service will start on `http://localhost:8080`

## API Endpoints

### Get Questions
```http
GET /v1/quiz/questions?amount=1&category=9&difficulty=easy&type=multiple
```

**Parameters:**
- `amount` (optional): Number of questions (1-50, default: 10)
- `category` (optional): Category ID (positive integer)
- `difficulty` (optional): Question difficulty (`easy`, `medium`, `hard`)
- `type` (optional): Question type (`multiple`, `boolean`)

**Response:**
```json
{
  "sessionId": "bf3ea02e-bd63-4094-8a0b-9a415b0e8c8f",
  "questions": [
    {
      "id": "df248005-6a30-4a3b-bb58-238e04ad7452",
      "question": "What is the German word for &quot;spoon&quot;?",
      "options": [
        "Essst&auml;bchen",
        "L&ouml;ffel",
        "Messer",
        "Gabel"
      ],
      "category": "General Knowledge",
      "difficulty": "medium"
    }
  ]
}
```

### Check Answers
```http
POST /v1/quiz/check-answers
Content-Type: application/json

{
    "sessionId": "bf3ea02e-bd63-4094-8a0b-9a415b0e8c8f",
    "answers": {
        "df248005-6a30-4a3b-bb58-238e04ad7452": 1
    }
}
```

**Response:**
```json
{
  "sessionId": "bf3ea02e-bd63-4094-8a0b-9a415b0e8c8f",
  "total": 1,
  "correct": 1,
  "details": [
    {
      "questionId": "df248005-6a30-4a3b-bb58-238e04ad7452",
      "correct": true,
      "correctIndex": 1,
      "givenIndex": 1
    }
  ]
}
```

### Get Categories
```http
GET /v1/quiz/categories
```

**Response:**
```json
{
  "categories": [
    {
      "id": 9,
      "name": "General Knowledge"
    }
  ]
}
```

## Configuration

Edit `src/main/resources/application.properties` to customize:

```properties
# OpenTDB Configuration
opentdb.default-question-amount=10
opentdb.base-url=https://opentdb.com

# Quiz Session Configuration (2 hours TTL)
quiz.session.ttl-seconds=7200

# Redis Configuration
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.password=
spring.data.redis.timeout=2000ms

# CORS Configuration
cors.allowed-origins=http://localhost:3000
cors.allowed-methods=GET,POST,OPTIONS
```

## Development

### Project Structure

```
src/main/java/nl/buxxit/triviaservice/
├── controller/          # REST controllers
├── service/            # Business logic
├── model/              # Domain models
├── dto/                # Data Transfer Objects
├── mapper/             # MapStruct mappers
├── config/             # Configuration classes
└── exception/          # Custom exceptions and handlers
```

### Key Dependencies

- **Spring Boot 3.5.4** - Framework
- **Spring Data Redis** - Redis integration
- **Spring Boot Validation** - Request validation
- **MapStruct 1.6.3** - Object mapping
- **Lombok** - Boilerplate code reduction

### Running Tests

```bash
# Run all tests
./mvnw test
```

### Building

```bash
# Clean and build
./mvnw clean package

# Skip tests
./mvnw clean package -DskipTests
```

## Error Handling

The API includes global exception handling with appropriate HTTP status codes:

- `400 Bad Request` - Invalid request parameters
- `404 Not Found` - Session not found
- `500 Internal Server Error` - Service errors
