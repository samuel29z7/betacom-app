Items Application
1. Architecture

This application is built using Spring Boot and follows a layered architecture:

Controller layer – exposes REST endpoints according to the task specification.
Service layer – contains business logic, including authorization checks, optimistic locking, and item management.
Repository layer – interacts with a MySQL database using Spring Data JPA.
Security – JWT-based authentication with role-based access control (OWNER, EDITOR, VIEWER).
Audit & History – Hibernate Envers tracks all changes to items (revisions).
Rate limiting – /login endpoint is protected using Bucket4j (max 5 attempts per minute per IP).
Soft delete – items are marked as deleted instead of being removed from the database.

This design ensures clear separation of concerns, testability, and adherence to the task specification.

2. Running the Application

Clone the repository:

git clone <repository-url>
cd <repository-folder>

Build the project:

./mvnw clean install

Configure the database in application.properties (MySQL):

spring.datasource.url=jdbc:mysql://localhost:3306/itemsdb
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

Run the application:

./mvnw spring-boot:run

Note: Docker or Docker Compose is not used; the application runs locally with MySQL.

3. Configurable Application Properties
# JWT configuration
jwt.secret=your-super-secret
jwt.expirationSeconds=3600

# Login rate limiting
spring.login.rate.limit=5
spring.login.rate.durationSeconds=60

# MySQL database configuration
spring.datasource.url=jdbc:mysql://localhost:3306/itemsdb
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

These properties allow you to adjust token lifetime, login rate limits, database credentials, and SQL logging.

4. Notes
   All endpoints are implemented according to the provided task specification.
   Minimal integration testing is included; no Testcontainers are used.