# SOA_PROJECT_FINAL_HACKTHON

Backend Microservices Architecture for Restaurant Management & Smart Kitchen Batching (Spring Boot 3.3.4, Java 21, Eureka, API Gateway, OpenFeign, JWT, PostgreSQL).

## Microservices
- `eureka-server` (Port `8761`): Netflix Eureka Service Registry
- `api-gateway` (Port `8080`): Spring Cloud Gateway with JWT Authentication, RBAC Filter, & Unified Swagger UI
- `KL1.1` (Port `8081`): User & Authentication Service (`user-service`)
- `KL2.1` (Port `8082`): Menu Management Service (`menu-service`)
- `KL3.1` (Port `8083`): Order & Kitchen Execution Service (`order-service`)
- `kitchen-batch-service` (Port `8084`): Smart Kitchen Batching & Order Consolidation Service

## Deployment
- **Cloud (Render 1-Click Blueprint)**: Uses `render.yaml` + per-service `Dockerfile`s
- **Docker Compose**: `docker compose up --build`
- **Local / STS**: `run-all-backend.bat` (Unified Swagger UI: `http://localhost:8080/swagger-ui.html`)
