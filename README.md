# Movie Recommendation System — Microservices

## Services & Ports

| Service        | Port | Swagger UI                              |
|----------------|------|-----------------------------------------|
| user-service   | 8083 | http://localhost:8083/swagger-ui.html   |
| movie-service  | 8081 | http://localhost:8081/swagger-ui.html   |
| rating-service | 8082 | http://localhost:8082/swagger-ui.html   |

## How to Run

### Step 1 — Start Kafka (requires Docker)
```bash
docker run -d --name kafka \
  -p 9092:9092 \
  -e KAFKA_CFG_PROCESS_ROLES=broker,controller \
  -e KAFKA_CFG_NODE_ID=1 \
  -e KAFKA_CFG_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093 \
  -e KAFKA_CFG_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
  -e KAFKA_CFG_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT \
  -e KAFKA_CFG_CONTROLLER_QUORUM_VOTERS=1@localhost:9093 \
  -e KAFKA_CFG_CONTROLLER_LISTENER_NAMES=CONTROLLER \
  bitnami/kafka:latest
```

### Step 2 — Start each service
```bash
cd movie-service  && mvn spring-boot:run
cd user-service   && mvn spring-boot:run
cd rating-service && mvn spring-boot:run
```

## Kafka Flow

When a rating is created via `POST /ratings` on rating-service:
1. rating-service **publishes** a `RatingCreatedEvent` to the `rating-created` topic
2. user-service **consumes** the event and logs it

You can see the event in the user-service console logs.

## Quick Test Flow

1. **Create a movie** `POST /movies` on port 8081
2. **Create a user** `POST /users` on port 8083
3. **Rate a movie** `POST /ratings` on port 8082 → triggers Kafka event
4. **Get recommendations** `GET /recommendations/user/{userId}` on port 8083

## Endpoints

### movie-service (8081)
- `POST   /movies`
- `GET    /movies/{id}`
- `GET    /movies/genre/{genre}?page=0&size=10`

### user-service (8083)
- `POST   /users`
- `GET    /users/{id}`
- `GET    /recommendations/user/{userId}`

### rating-service (8082)
- `POST   /ratings`
- `GET    /ratings/user/{userId}`

## Notes
- `user-service` calls `movie-service` and `rating-service` via Feign clients
- All services use PostgreSQL — update `your_password` in each `application.properties`
- Recommendation logic: top-rated genre → fallback to Action/Comedy/Drama
- Kafka topic: `rating-created`
