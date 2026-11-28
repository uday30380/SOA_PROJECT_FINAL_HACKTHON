# SOA_PROJECT_FINAL_HACKTHON

Restaurant Management System built with Spring Boot Microservices, Eureka Service Discovery, Spring Cloud API Gateway, JWT Security, PostgreSQL, and React.

## Architecture
- `eureka-server` (Port `8761`): Netflix Eureka Service Registry
- `api-gateway` (Port `8080`): Spring Cloud Gateway with JWT Authentication & RBAC Filter + Unified Swagger UI
- `KL1.1` (Port `8081`): User & Authentication Service (`user-service`)
- `KL2.1` (Port `8082`): Menu Management Service (`menu-service`)
- `KL3.1` (Port `8083`): Order & Kitchen Execution Service (`order-service`)
- `frontend` (Port `5173`): React + Vite Frontend

## Quick Start
1. Ensure PostgreSQL is running on `localhost:5432` with database `restaurant_db` (`postgres` / `root`).
2. Run `run-all-backend.bat` (or start services in STS: `eureka-server` -> `KL1.1` -> `KL2.1` -> `KL3.1` -> `api-gateway`).
3. Open Swagger UI: `http://localhost:8080/swagger-ui.html`
4. Open Eureka Dashboard: `http://localhost:8761`
