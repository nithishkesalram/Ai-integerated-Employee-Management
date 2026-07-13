# Project From Scratch

This project is one strong enterprise-style application, not a group of tiny CRUD demos.

## Big Picture

The app has three layers:

1. Frontend: React screens that users click.
2. Backend: Spring Boot REST APIs that hold business logic.
3. Infrastructure: MySQL stores data, Redis caches fast reads, Kafka carries events, Docker runs the stack.

## Core Flow

1. A user logs in with email and password.
2. The backend returns a JWT token.
3. React stores that token and sends it with every protected API request.
4. Spring Security checks the token and role.
5. Controllers receive requests, services apply business rules, repositories save data.

## Feature Map

Authentication:
Login returns a JWT. The JWT proves who the user is.

Authorization:
Roles decide what the user can do. Admin and HR can manage records. Normal users can read and create orders.

Employee Management:
Employee CRUD stores profile, department, role, skills, salary, status, and profile image.

Product Management:
Products have SKU, name, price, stock, active status, and image upload.

Order Management:
An order contains customer details and product items. Creating an order reduces product stock.

Payment Simulation:
The app does not call a real payment gateway. `CARD`, `UPI`, `NET_BANKING`, and `WALLET` succeed. `FAIL_TEST` fails on purpose.

Redis Cache:
`GET /api/products/catalog` is cached as `productCatalog`. Product/order stock changes clear that cache. Local demo uses simple memory cache. Docker profile uses Redis.

Kafka Events:
Orders publish events such as `ORDER_CREATED`, `PAYMENT_SUCCEEDED`, `PAYMENT_FAILED`, `ORDER_CANCELLED`, and `ORDER_FULFILLED`. Docker profile sends them to Kafka. Local demo logs them.

File Upload:
Employee profile photos, product images, and RAG text/Markdown documents are uploaded through multipart APIs.

Swagger:
Swagger documents and tests the backend APIs at `http://localhost:8080/swagger-ui.html`.

Docker:
`docker compose up --build` runs MySQL, Redis, Kafka, backend, and frontend together.

Unit Tests:
Mapper tests check DTO conversion. Order service tests check real business rules: stock reduction, totals, and failed payment status.

Logging:
Services log important events. Unexpected exceptions are logged by the global exception handler.

Global Exception Handling:
The backend returns consistent `ProblemDetail` errors instead of random stack traces.

## RAG

RAG means Retrieval-Augmented Generation.

In this app:

1. Upload a `.txt` or `.md` file in the AI Assistant RAG tab.
2. The backend splits it into chunks.
3. If OpenAI embeddings are available, each chunk gets an embedding vector.
4. When you ask a question, the backend retrieves the closest chunks.
5. The AI answers using those chunks and returns sources.

Good demo file: `docs/sample-rag-knowledge.md`.

## MCP

MCP means Model Context Protocol. The basic idea is that an AI assistant can call tools from your app.

This project includes an MCP-style tool gateway:

- `GET /api/mcp/tools`
- `POST /api/mcp/tools/{toolName}/call`
- `POST /api/mcp` for a small JSON-RPC style flow

Available tools:

- `employee.search`
- `product.catalog`
- `order.metrics`
- `rag.ask`

## Important Backend Packages

- `auth`: login/register/JWT responses
- `security`: JWT, roles, Spring Security rules
- `employee`: employee CRUD and upload
- `product`: product CRUD, stock, cache eviction
- `order`: order lifecycle and payment state
- `payment`: payment simulator
- `events`: Kafka or logging event publisher
- `rag`: document upload, chunk retrieval, RAG chat
- `mcp`: tool list and tool call endpoints
- `exception`: global error handling
- `config`: CORS, Swagger, cache, Kafka, seed data

## Commands

Run backend tests:

```powershell
cd backend
mvn test
```

Run frontend build:

```powershell
cd frontend
npm.cmd run build
```

Run full stack:

```powershell
docker compose up --build
```
