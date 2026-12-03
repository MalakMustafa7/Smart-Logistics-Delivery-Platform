# Smart Logistics & Delivery Platform

A backend system for managing delivery operations, from shipment creation and pricing to automatic delivery-agent assignment and shipment tracking.

Built with **Java 21, Spring Boot, MySQL, and Spring Security**, the platform focuses on practical backend engineering concepts such as secure authentication, transaction management, concurrency control, geospatial queries, and integration with external routing services.

## Overview

Smart Logistics is a delivery management platform that allows customers to request shipments, receive delivery quotes, and track shipment progress.

The system integrates with **OpenRouteService (ORS)** to calculate routes and estimate delivery distances. It also automatically assigns eligible delivery agents based on their current locations and availability.

The project is designed around realistic logistics workflows rather than basic CRUD operations.

## Key Features

### Authentication & Security
- JWT-based authentication.
- Access-token and refresh-token management.
- Refresh-token rotation and reuse detection.
- Session revocation and access-token version validation.
- Role-based authorization for Customers, Delivery Agents, and Admins.
- Secure password hashing.

### Customer & Delivery Agent Management
- Customer registration.
- Delivery-agent registration with an approval workflow.
- Admin approval and rejection of delivery agents.
- Delivery-agent availability management.
- Delivery-agent location updates.

### Shipment Management
- Shipment quote generation using OpenRouteService.
- Dynamic pricing based on distance and shipment weight.
- Signed, short-lived quote tokens.
- Shipment creation using validated quotes.
- Protection against duplicate shipment creation using database constraints.
- Shipment status management and status history.
- Paginated shipment retrieval.

### Automatic Delivery Assignment
- Automatic assignment of eligible delivery agents.
- Geospatial filtering using MySQL spatial functions.
- Agent selection based on proximity to the pickup location.
- Availability management using conditional database updates.
- Prevention of conflicting assignments through concurrency control.
- Scheduled retries for shipments that remain pending.

### External Service Integration
- OpenFeign integration with OpenRouteService.
- Configurable connection and read timeouts.
- External API calls handled separately from database transactions.

## Technology Stack

| Category | Technologies |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot |
| Database | MySQL |
| ORM | Spring Data JPA / Hibernate |
| Database Migrations | Flyway |
| Security | Spring Security, JWT |
| HTTP Client | Spring Cloud OpenFeign |
| Routing | OpenRouteService |
| Build Tool | Maven |

## Main Business Workflow

1. A customer registers and authenticates.
2. The customer requests a shipment quote.
3. The system calculates the route using OpenRouteService.
4. The pricing component calculates the shipment cost.
5. The system returns a signed quote token with a limited validity period.
6. The customer submits the quote to create a shipment.
7. The shipment is initially stored with a `PENDING` status.
8. The assignment process searches for eligible delivery agents near the pickup location.
9. An eligible agent is assigned, and their availability changes accordingly.
10. The shipment progresses through its lifecycle, with status changes recorded in the shipment history.

## Shipment Lifecycle

`PENDING → ASSIGNED → PICKED_UP → IN_TRANSIT → DELIVERED`

A shipment may also transition to `DELIVERY_FAILED` according to the supported business rules.

## Delivery Agent Assignment

The assignment process considers several conditions:

- The agent must be approved.
- The agent must be available.
- The agent's location must be sufficiently recent.
- The agent must be within the configured maximum distance from the pickup location.

MySQL spatial queries are used to filter nearby candidates.

Conditional database updates help prevent multiple shipments from being assigned to the same agent concurrently.

Shipments that cannot be assigned remain pending and can be retried by the scheduled assignment process.

## Database & Transaction Management

The project uses Flyway to manage database schema changes and Hibernate with schema validation.

Important implementation considerations include:

- Database constraints for data integrity.
- Transactional shipment creation and assignment.
- Conditional updates for agent availability.
- Shipment status history for tracking business-state transitions.

## External Routing Integration

OpenRouteService is used for route calculations and distance estimation.

The integration is implemented through Spring Cloud OpenFeign, with configurable connection and read timeouts to avoid waiting indefinitely for external service responses.

## Getting Started

### Prerequisites

- Java 21
- Maven
- MySQL
- OpenRouteService API key

### Configuration

Configure the following application properties using environment variables or your local configuration:

- MySQL database URL, username, and password.
- OpenRouteService base URL and API key.
- JWT signing secret and expiration settings.
- Refresh-token expiration settings.
- Quote-token signing secret and expiration settings.

**Do not commit real credentials, API keys, or signing secrets to the repository.**

### Run the Application

1. Clone the repository.
2. Configure the required environment variables.
3. Create the MySQL database.
4. Run the application using Maven.

Flyway will manage the database migrations during application startup.

## Project Goals

This project demonstrates practical backend engineering skills, including:

- Designing secure REST APIs.
- Implementing authentication and authorization.
- Managing complex business workflows.
- Integrating external services.
- Handling concurrent operations.
- Working with geospatial database queries.
- Maintaining data consistency through transactions and database constraints.

## Future Improvements

- More advanced delivery-agent selection strategies.
- Improved observability and monitoring.
- Distributed rate limiting for external API calls.
- Automated integration and concurrency testing.
- Live shipment location tracking.

---

**Project Status:** Under development.
