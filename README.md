# 🛒 CartX – Event-Driven E-Commerce Microservices Platform

CartX is a production-grade, distributed e-commerce backend built using **Java 21**, **Spring Boot 4.2**, and **Spring Cloud**. It follows a **Database-per-Service** architecture, centralized API routing, service discovery, Redis caching, and is designed for event-driven Saga orchestration.

---

## 🏗️ Architecture Overview

```text
                        ┌──────────────────────┐
                        │    API Gateway       │ :8080
                        │  (Spring Cloud GW)   │
                        └──────────┬───────────┘
                                   │
                  ┌────────────────┼────────────────┐
                  ▼                ▼                ▼
         ┌────────────────┐ ┌──────────────┐ ┌────────────────┐
         │ Product Service│ │ Cart Service │ │Inventory Service│
         │     :8081      │ │    :8082     │ │     :8083      │
         │   (MySQL)      │ │   (Redis)    │ │    (MySQL)     │
         └───────┬────────┘ └──────┬───────┘ └───────┬────────┘
                 │                 │                 │
                 └─────────────────┼─────────────────┘
                                   ▼
                        ┌──────────────────────┐
                        │  Discovery Service   │ :8761
                        │      (Eureka)        │
                        └──────────────────────┘
