## Running

Prerequisites: JDK 25, Docker running.

./gradlew bootRun  
starts Postgres via compose.yaml, runs migrations and sample data, starts the app

./gradlew test  
tests use Testcontainers, no setup needed

GET http://localhost:8080/api/orders