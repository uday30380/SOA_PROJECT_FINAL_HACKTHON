# BistroFlow — Multi-Channel Restaurant Management & Smart Kitchen Batching System

## 1. Project Overview
**BistroFlow** is a modular **Service-Oriented Architecture (SOA)** Restaurant Management System built with **Spring Boot 3.3.4 (Java 21)**, **Spring Cloud 2023.0.3**, **Netflix Eureka**, **Spring Cloud API Gateway**, **OpenFeign**, **JWT Security**, **PostgreSQL**, and **React (Vite)**.

It decomposes restaurant operations into independent microservices with centralized routing, role-based access control (RBAC), inter-service communication, and a **Smart Kitchen Batching & Order Consolidation Service** that groups identical dish orders arriving within a configurable time window for Owner/Admin approval.

---

## 2. Microservices Architecture

| Service | Module / ID | Port | Responsibility |
| :--- | :--- | :--- | :--- |
| **Service Discovery** | `eureka-server` | `8761` | Central Netflix Eureka registry for dynamic service lookup |
| **API Gateway** | `api-gateway` | `8080` | Routing, JWT validation, RBAC enforcement, CORS, global error handling, unified Swagger UI |
| **User & Auth Service** | `KL1.1` (`user-service`) | `8081` | Registration, BCrypt hashing, JWT issuance, user management, seeded accounts |
| **Menu Service** | `KL2.1` (`menu-service`) | `8082` | Menu catalog CRUD, availability toggling (`AVAILABLE` / `UNAVAILABLE`) |
| **Order Service** | `KL3.1` (`order-service`) | `8083` | Order placement, Feign price/availability verification, kitchen status updates |
| **Smart Kitchen Batching** | `kitchen-batch-service` | `8084` | Consolidates matching dish orders within a 2-minute window with Admin approval |
| **Web Frontend** | `frontend` | `5173` | React + Vite customer, staff, and admin portals |

---

## 3. Unique Feature: Smart Kitchen Batching & Order Consolidation
1. **First Order (e.g., 6:30 PM)**: Customer 1 orders `1x Chicken Biryani`. `order-service` notifies `kitchen-batch-service` via OpenFeign, opening a `KitchenBatch` (`totalQuantity = 1`, `status = OPEN`) with a 2-minute window (`batch.window-minutes=2`).
2. **Second Order Within Window (e.g., 6:31 PM)**: Customer 2 orders `2x Chicken Biryani`. `kitchen-batch-service` detects the active batch and queues a **`PENDING_APPROVAL`** merge request.
3. **Owner / Admin Approval**:
   * **Approve** (`PUT /api/kitchen-batches/approvals/{approvalId}/approve`): Atomically (`@Transactional`) merges the quantity into the active batch (`1 + 2 = 3`).
   * **Reject** (`PUT /api/kitchen-batches/approvals/{approvalId}/reject`): Marks the request `REJECTED` and creates a separate `KitchenBatch`.
4. **Separate Billing Preserved**: Customers retain their own individual `orderId`, totals, and order history while the kitchen prepares consolidated dish quantities.

---

## 4. Default Seeded Accounts
| Role | Email | Password |
| :--- | :--- | :--- |
| **ADMIN** | `admin@example.com` | `Admin@123` |
| **CUSTOMER** | `customer@example.com` | `Customer@123` |
| **STAFF** | `staff@example.com` | `Staff@123` |

---

## 5. Database Schema & pgAdmin 4 Queries
* **Connection**: `localhost:5432` | **Database**: `restaurant_db` | **User**: `postgres` | **Password**: `root`
* **Tables**: `users`, `menu_items`, `orders`, `order_items`, `kitchen_batches`, `batch_order_links`

```sql
SELECT o.order_id, u.name AS customer, o.status, oi.item_name, oi.quantity, oi.subtotal, o.total_amount
FROM orders o
JOIN users u ON o.user_id = u.id
JOIN order_items oi ON o.order_id = oi.order_id
ORDER BY o.order_id DESC;

SELECT kb.batch_id, kb.item_name, kb.total_quantity, kb.status, bol.order_id, bol.quantity, bol.approval_status, bol.reviewed_by
FROM kitchen_batches kb
JOIN batch_order_links bol ON kb.batch_id = bol.batch_id
ORDER BY kb.batch_id DESC, bol.id;
```

---

## 6. Quick Start & Links
* **Start All Backend Services**: `run-all-backend.bat`
* **Stop All Backend Services**: `stop-backend.bat`
* **Unified Swagger UI**: http://localhost:8080/swagger-ui.html
* **Eureka Dashboard**: http://localhost:8761
* **GitHub Repository**: https://github.com/uday30380/SOA_PROJECT_FINAL_HACKTHON
