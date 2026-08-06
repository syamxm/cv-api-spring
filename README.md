# cv-api-spring

Spring Boot reimplementation of the Node `cv-api`.

Java 21, Spring Boot 3.5.x, Maven wrapper.

## Dev

Copy env and start the local database:

```bash
cp .env.example .env
docker compose -f docker-compose.dev.yml --env-file .env up -d
```

Run the app:

```bash
./mvnw spring-boot:run
```

No JDK is installed on this machine yet, so builds can also run in a container:

```bash
docker run --rm -v "$PWD":/app -v cv_spring_m2:/root/.m2 -w /app \
  maven:3.9-eclipse-temurin-21 mvn verify
```

## Health

```bash
curl http://localhost:2125/actuator/health
```
