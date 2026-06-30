# AI-Powered Employee Management System

Full-stack Employee Management System built with Spring Boot 3, React, MySQL, JWT security, OpenAPI, and Spring AI/OpenAI.

## Features

- JWT authentication with Admin, HR, and User roles
- Employee CRUD with pagination, sorting, search, skill tags, status, and profile picture upload
- AI chat assistant using retrieval over employee profiles
- Semantic employee search using embeddings with lexical fallback
- AI-generated performance reviews
- AI-generated HR emails
- Analytics dashboard with department/status charts, top skills, and AI insights
- Swagger/OpenAPI documentation
- H2 demo mode plus MySQL profile for production-style setup

## Project Structure

```text
backend/     Spring Boot API
frontend/    React + Material UI app
database/    MySQL helper scripts
docs/        Interview preparation notes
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

## Run With MySQL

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
```

## API Docs

After starting the backend, open:

`http://localhost:8080/swagger-ui.html`

## AI Design

The AI assistant retrieves relevant employee profiles before prompting the LLM. Semantic search uses Spring AI embeddings to compare a natural-language query against employee profile documents. If the OpenAI call fails, the backend falls back to lexical scoring and deterministic generated text so the app still works during demos.

## Resume Bullet

Developed a full-stack AI-powered Employee Management System using Spring Boot 3, React, MySQL, JWT, Spring Data JPA, and Spring AI. Implemented secure employee CRUD APIs, role-based access, OpenAPI documentation, AI chatbot with retrieval over employee data, embedding-based semantic skill search, AI-generated reviews/emails, and analytics dashboards with AI insights.
