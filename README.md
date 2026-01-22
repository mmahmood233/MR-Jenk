# E-Commerce Microservices Platform with Jenkins CI/CD

A complete e-commerce platform built with microservices architecture, featuring automated CI/CD pipeline using Jenkins.

## Architecture

This project consists of 4 microservices:

- **User Service** - User authentication and management
- **Product Service** - Product catalog and inventory
- **Order Service** - Order processing and management
- **Inventory Service** - Stock management and tracking

## Tech Stack

### Backend
- Java 17
- Spring Boot 3.2.0
- Maven
- PostgreSQL
- JUnit 5 & Mockito

### Frontend
- Angular 17
- Tailwind CSS
- TypeScript

### DevOps
- Jenkins (Docker-based)
- Docker & Docker Compose
- Git

## Project Structure

```
MR-Jenk/
├── services/
│   ├── user-service/
│   ├── product-service/
│   ├── order-service/
│   └── inventory-service/
├── frontend/
│   └── ecommerce-app/
├── jenkins/
│   ├── Dockerfile
│   └── plugins.txt
├── docker-compose.yml
├── Jenkinsfile
└── README.md
```

## Prerequisites

- Java 17+
- Maven 3.8+
- Node.js 18+
- Docker & Docker Compose
- Git

## Quick Start

### 1. Clone the Repository

```bash
git clone <your-repo-url>
cd MR-Jenk
```

### 2. Start Jenkins

```bash
docker-compose up -d jenkins
```

Access Jenkins at `http://localhost:8080`

### 3. Build All Services

```bash
# Build backend services
cd services/user-service && mvn clean install
cd ../product-service && mvn clean install
cd ../order-service && mvn clean install
cd ../inventory-service && mvn clean install

# Build frontend
cd ../../frontend/ecommerce-app
npm install
npm run build
```

### 4. Run with Docker Compose

```bash
docker-compose up -d
```

### 5. Access Applications

- **Frontend**: http://localhost:4200
- **User Service**: http://localhost:8081
- **Product Service**: http://localhost:8082
- **Order Service**: http://localhost:8083
- **Inventory Service**: http://localhost:8084
- **Jenkins**: http://localhost:8080

## CI/CD Pipeline

The Jenkins pipeline includes the following stages:

1. **Checkout** - Fetch latest code from Git
2. **Build** - Compile all microservices
3. **Test** - Run automated tests (JUnit, Jasmine/Karma)
4. **Code Quality** - Static code analysis
5. **Package** - Create Docker images
6. **Deploy** - Deploy to target environment
7. **Rollback** - Automatic rollback on failure
8. **Notify** - Send build status notifications

### Pipeline Triggers

- Automatic trigger on Git push
- Manual trigger via Jenkins UI
- Scheduled builds (optional)

## Testing

### Backend Tests

```bash
cd services/<service-name>
mvn test
```

### Frontend Tests

```bash
cd frontend/ecommerce-app
npm test
```

## Deployment

### Local Deployment

```bash
docker-compose up -d
```

### Production Deployment

Configure deployment credentials in Jenkins:
- AWS credentials (if using AWS)
- Docker registry credentials
- Notification webhooks (Slack/Email)

## Rollback Strategy

The pipeline includes automatic rollback:
- Previous Docker images are tagged with version numbers
- Failed deployments automatically revert to last stable version
- Manual rollback available via Jenkins parameters

## Notifications

Build notifications are sent via:
- Email (configure SMTP in Jenkins)
- Slack (configure webhook URL)

## Clean Code Principles Applied

This project follows professional coding standards:

- **Single Responsibility Principle** - Each class has one job
- **Thin Controllers** - Controllers only handle HTTP
- **Clear Naming** - Self-documenting code
- **Defensive Programming** - Input validation and error handling
- **Separation of Concerns** - DTOs, Entities, and Services are separated
- **Transaction Management** - Clear transaction boundaries
- **Comprehensive Logging** - Meaningful logs for debugging

## Security

- Credentials managed via Jenkins secrets
- Environment variables for sensitive data
- Role-based access control in Jenkins
- API authentication and authorization

## Bonus Features

- **Parameterized Builds** - Choose deployment environment
- **Distributed Builds** - Parallel execution on multiple agents
- **Build Artifacts** - Stored for rollback capability
- **Test Reports** - Comprehensive test result visualization

## Contributing

1. Create a feature branch
2. Make changes following clean code principles
3. Write tests for new functionality
4. Push and create a pull request
5. Jenkins will automatically run the pipeline

## License

MIT License

## Author

Mohammed Mahmood
