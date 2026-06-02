# Distributed URL Shortener

A distributed URL shortener built with Java and Spring Boot, using Base62 encoding and consistent hashing for key distribution.

## Architecture

- **Base62 encoding** for compact short URLs.
- **Consistent hashing** to distribute short URL keys across backend nodes in a scalable way.
- **Two-tier lookup:**
  - 1) Redis cache with TTL for high-speed URL resolution.
  - 2) MySQL persistence as the durable source of truth.
- **Docker Compose** containerization for the application, Redis, and MySQL services.

## Key Features

- Short URL generation with Base62-encoded keys.
- Distributed key mapping using consistent hashing.
- Cache-first resolution in Redis, with fallback to MySQL on cache miss.
- Redis TTL ensures frequently accessed mappings stay hot.
- MySQL persistence for long-term storage and reliability.

## Tech Stack

- Java 17
- Spring Boot
- Redis
- MySQL
- Docker
- Docker Compose
- Base62 Encoding
- Consistent Hashing

## Getting Started

1. Install Docker and Docker Compose.
2. Configure `application.properties` for Redis and MySQL connection details.
3. Build the application:
   ```bash
   ./gradlew build
   ```
4. Start services:
   ```bash
   docker compose up --build
   ```

## Notes

This project is designed for distributed URL shortening with cache-backed persistence and containerized deployment.

## API Endpoints

- `POST /api/shorten` - create a short URL from a JSON payload:
  ```json
  { "url": "https://example.com" }
  ```
- `GET /{shortKey}` - redirect to the original URL.
- `GET /api/resolve/{shortKey}` - resolve a short key and return the original URL.

## Docker Compose

Start the application with Redis and MySQL:

```bash
docker compose up --build
```

The app will be available at `http://localhost:8080`.

## Local Build

Build with Gradle:

```bash
./gradlew build
```

Then run the generated JAR:

```bash
java -jar build/libs/urlShortener-0.0.1-SNAPSHOT.jar
```
