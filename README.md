# ShopSphere – E-Commerce Microservices Application

ShopSphere is a Java-based e-commerce backend application built using Spring Boot and a microservices architecture. It separates core e-commerce functionalities into independent services and uses Apache Kafka for event-driven communication.

The project demonstrates REST API development, service-to-service communication, database integration, authentication, containerization, and CI/CD practices.

## Architecture

ShopSphere consists of five independent microservices:

| Microservice | Responsibility | Port |
|---|---|---:|
| Product Service | Product management and inventory | 8080 |
| Cart Service | Shopping cart management | 8081 |
| Order Service | Order processing and order events | 8082 |
| Payment Service | Payment processing | 8083 |
| Notification Service | Consuming order events for notification processing | 8084 |

## Technology Stack

**Backend**
- Java 21
- Spring Boot
- Spring MVC
- Spring Data JPA / Hibernate
- Spring Security and JWT
- REST APIs

**Database and Messaging**
- MySQL
- Apache Kafka
- JSON event serialization

**DevOps and Deployment**
- Git and GitHub
- Docker
- Jenkins
- AWS Elastic Container Registry (ECR)
- AWS EC2
- Maven

## Key Features

- Microservices-based backend architecture.
- RESTful APIs for e-commerce operations.
- Product and inventory management.
- Shopping cart and order processing.
- JWT-based authentication.
- Internal API key configuration for service communication.
- MySQL database integration.
- Event-driven communication using Apache Kafka.
- Docker multi-stage builds for service containerization.
- Jenkins CI pipeline for building application services and Docker images.
- AWS ECR image storage and EC2 deployment.

## Kafka Event-Driven Communication

ShopSphere uses Apache Kafka to communicate order events asynchronously.

**Example event flow:**

1. A customer places an order.
2. Order Service processes the order.
3. Order Service publishes an `order-created` event to Kafka.
4. Order Service and Notification Service consume events using separate consumer groups.
5. Notification Service deserializes the JSON event and processes the order information.

Kafka topic: `order-created`

Consumer groups:
- `shopsphere-order-group`
- `shopsphere-notification-group`

The Notification Service currently demonstrates event consumption and notification-processing logs. Actual email and SMS delivery is not yet implemented.

## Docker and Jenkins CI Pipeline

Each microservice has its own Dockerfile.

The Dockerfiles use multi-stage builds:
- Maven and Java 21 for application compilation and packaging.
- Java 21 runtime image for running the packaged application.

The Jenkins pipeline:
1. Checks Docker availability.
2. Builds the microservice applications using Maven.
3. Creates Docker images for the five services.
4. Tags the generated images.

## AWS Deployment

AWS services used:
- Amazon ECR – storing Docker images.
- Amazon EC2 – hosting application containers.

Product Service and Cart Service have been deployed to EC2 as part of the deployment work. Deployment of the remaining services is still in progress.

## Environment Configuration

Sensitive configuration is supplied through environment variables instead of hardcoding credentials in source code.

Examples:

| Variable | Purpose |
|---|---|
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | JWT signing secret |
| `INTERNAL_API_KEY` | Internal service authentication |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka broker address |

Never commit actual credentials, `.env` files, private keys, or production configuration files to GitHub.

## Project Structure

```text
ShopSphere/
│
├── product-service/
├── cart-service/
├── order-service/
├── payment-service/
├── notification-service/
│
├── Jenkinsfile
└── .gitignore
```

Each service maintains its own application code, Maven configuration, resources, and Dockerfile.

## Project Goals

This project is developed to strengthen practical knowledge of:

- Java full-stack and backend development.
- Spring Boot microservices.
- REST API design and integration.
- Kafka producers and consumers.
- Database integration.
- Docker containerization.
- Jenkins CI pipelines.
- AWS cloud deployment.

## Author

**Java Backend / Full Stack Developer**

GitHub: https://github.com/RohithDeve