# Enterprise Employee Commerce AI System

Full-stack enterprise-style project built with Spring Boot 3, React, MySQL, JWT security, OpenAPI, Redis cache, Kafka events, Docker, and Spring AI/OpenAI.

## Features

- JWT authentication with Admin, HR, and User roles
- Employee CRUD with pagination, sorting, search, skill tags, status, and profile picture upload
- Product catalog management with image upload and stock tracking
- Order management with stock reservation, payment simulation, cancellation, and fulfillment
- Redis-backed product catalog cache when the Docker profile is used
- Kafka domain events for order creation, payment results, cancellation, and fulfillment
- AI chat assistant using retrieval over employee profiles
- RAG knowledge base with text/Markdown upload, chunking, embeddings, chat, and source citations
- MCP-style tool gateway exposing employee search, product catalog, order metrics, and RAG ask tools
- Semantic employee search using embeddings with lexical fallback
- AI-generated performance reviews
- AI-generated HR emails
- Analytics dashboard with department/status charts, top skills, and AI insights
- Swagger/OpenAPI documentation
- Global exception handling, logging, Docker, and focused unit/integration tests
- H2 demo mode plus MySQL/Docker profile for production-style setup

## Project Structure

```text
backend/     Spring Boot API
frontend/    React + Material UI app
database/    MySQL helper scripts
docs/        Beginner guide and interview preparation notes
```

## Default Demo Login

- Admin: `admin@example.com` / `admin123`
- HR: `hr@example.com` / `hr12345`

## Run With H2 Demo Database

```powershell
cd backend
mvn spring-boot:run
```

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

Open `http://127.0.0.1:5173`.

## Run The Full Docker Stack

Docker starts MySQL, Redis, Kafka, backend, and frontend:

```powershell
docker compose up --build
```

Open `http://localhost:5173`.

Backend API: `http://localhost:8080`

Swagger: `http://localhost:8080/swagger-ui.html`

## Run With MySQL Only

```powershell
docker compose up -d mysql
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

Required env values can live in `.env.local`:

```text
OPENAI_API_KEY=...
DB_URL=jdbc:mysql://localhost:3306/employee_ai?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=root
JWT_SECRET=replace-with-a-long-random-secret
APP_KAFKA_ENABLED=false
CACHE_TYPE=simple
```

## API Docs

After starting the backend, open:

`http://localhost:8080/swagger-ui.html`

## Interview Preparation

- `docs/interview-questions.md` has quick interview Q&A.
- `docs/production-interview-prep.md` has deeper 1 year Java developer production-level preparation.

## AI Design

The AI assistant retrieves relevant employee profiles before prompting the LLM. RAG document chat retrieves uploaded knowledge chunks before answering. Semantic search uses Spring AI embeddings where available and lexical scoring as a fallback.

## Learning Path

Start with `docs/project-from-scratch.md`. It explains JWT, roles, CRUD, Redis, Kafka, payments, RAG, MCP, Docker, tests, logging, and exception handling in beginner terms.

## Resume Bullet

Developed a full-stack enterprise employee commerce AI system using Spring Boot 3, React, MySQL, Redis, Kafka, JWT, Spring Data JPA, Docker, OpenAPI, and Spring AI/OpenAI. Implemented role-based employee/product/order APIs, payment simulation, file uploads, Redis caching, Kafka event publishing, global exception handling, logging, unit/integration tests, RAG document chat, and MCP-style AI tool endpoints.
