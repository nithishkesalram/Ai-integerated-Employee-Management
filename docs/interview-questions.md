# Interview Questions and Answers

## Project Overview

**Q: Explain your project in two minutes.**
A: It is a full-stack employee management system with a Spring Boot backend, React frontend, JWT authentication, employee CRUD, analytics, and AI workflows. The backend exposes secure REST APIs, stores employees in MySQL, and uses Spring AI with OpenAI for chatbot answers, semantic search, performance reviews, and HR email generation.

**Q: What makes this project different from a normal CRUD app?**
A: It combines enterprise backend features with AI. The interviewer can see authentication, authorization, JPA, validation, pagination, file upload, OpenAPI, dashboards, RAG-style retrieval, embeddings, and LLM-generated HR content in one project.

**Q: What is the best feature to highlight?**
A: The AI assistant with retrieval-augmented generation. It retrieves employee records relevant to a question, builds context, and asks the LLM to answer only from that context.

## Spring Boot

**Q: Why did you use Spring Boot?**
A: Spring Boot reduces setup work, provides production-ready starters, integrates well with Spring Security/JPA/Validation, and makes REST API development faster.

**Q: What is dependency injection?**
A: Dependency injection means objects receive their dependencies from the Spring container instead of creating them directly. This makes code easier to test and change.

**Q: What is a Spring Bean?**
A: A Spring Bean is an object managed by the Spring container. Services, controllers, repositories, and configuration classes are examples.

**Q: What is the difference between `@Controller` and `@RestController`?**
A: `@Controller` returns views by default. `@RestController` combines `@Controller` and `@ResponseBody`, so methods return JSON/XML API responses.

**Q: How is validation handled?**
A: Request DTOs use Jakarta Validation annotations like `@NotBlank`, `@Email`, and `@Size`. Invalid requests are handled by a global exception handler.

## REST API

**Q: What endpoints did you build?**
A: Auth endpoints for login/register/profile, employee CRUD endpoints, dashboard summary endpoint, and AI endpoints for chat, semantic search, performance review, and email generation.

**Q: Why use DTOs instead of exposing entities?**
A: DTOs prevent overexposing internal database structure, make validation clearer, and allow API responses to evolve separately from JPA entities.

**Q: How did you implement pagination and sorting?**
A: The employee API accepts Spring Data `Pageable`, returning a `Page<EmployeeResponse>` with content, total count, page number, and size.

## Spring Data JPA and MySQL

**Q: What is JPA?**
A: JPA is a Java specification for ORM. Hibernate is the implementation used by Spring Boot to map Java entities to database tables.

**Q: What is an entity?**
A: An entity is a Java class mapped to a database table using `@Entity`.

**Q: What is the difference between `JpaRepository` and `JpaSpecificationExecutor`?**
A: `JpaRepository` provides CRUD and pagination methods. `JpaSpecificationExecutor` lets us build dynamic queries for search filters.

**Q: How are skills stored?**
A: Skills use `@ElementCollection`, so each employee can have a set of skill strings stored in a separate join table.

**Q: Why include H2 if the project uses MySQL?**
A: H2 makes the project easy to run for demos and tests. The MySQL profile shows the production-style database setup.

## Security

**Q: How does JWT authentication work here?**
A: On login, the backend validates email/password and issues a signed JWT. The frontend stores the token and sends it in the `Authorization: Bearer` header. Spring Security validates the token for protected APIs.

**Q: Why use BCrypt?**
A: BCrypt is a slow adaptive hash designed for passwords. Plain text passwords are never stored.

**Q: How is role-based access implemented?**
A: JWT includes the user role. Spring Security converts that claim into `ROLE_ADMIN`, `ROLE_HR`, or `ROLE_USER`, and controllers use authorization rules.

**Q: Which APIs are public?**
A: Login, register, health, Swagger, H2 console, and uploaded profile images. Employee and AI APIs require authentication.

## AI and RAG

**Q: What is RAG?**
A: Retrieval-Augmented Generation means retrieving relevant data first, then passing that context to the LLM so the answer is grounded in application data.

**Q: How does the chatbot work?**
A: It searches employee profiles related to the question, formats them as context, and sends the question plus context to the LLM.

**Q: What are embeddings?**
A: Embeddings are numerical vector representations of text. Similar meanings are close together in vector space.

**Q: How does semantic search work?**
A: The app embeds the query and each employee profile document, calculates cosine similarity, and returns the highest-scoring employees.

**Q: What happens if the AI API fails?**
A: The backend catches the failure and returns fallback responses or lexical search results. This keeps demos stable.

**Q: How would you improve the AI module?**
A: Add a persistent vector database, chunking strategy, audit logs, prompt versioning, response evaluation, caching, and permission-aware retrieval.

## React

**Q: Why React?**
A: React is good for component-based UI, fast iteration, and building interactive dashboards/forms.

**Q: How does the frontend call APIs?**
A: Axios is configured with a base URL and adds the JWT token to protected requests.

**Q: How is route protection handled?**
A: `ProtectedRoute` checks authentication state and redirects unauthenticated users to login.

**Q: Why Material UI?**
A: It provides accessible, polished components like tables, dialogs, tabs, forms, icons, and layout primitives.

## Testing and Quality

**Q: What did you test?**
A: Focused tests cover mapper behavior and core backend build correctness. In a larger version, I would add integration tests for auth, employee APIs, and AI fallback behavior.

**Q: How would you test secured endpoints?**
A: Use Spring Security Test with MockMvc, generate JWTs or mock users, and assert role-based access for Admin/HR/User.

## System Design

**Q: How would you deploy this?**
A: Package the backend as a container, build the frontend as static assets, use managed MySQL, store secrets in environment variables, and run behind a reverse proxy.

**Q: How would you scale semantic search?**
A: Store embeddings in a vector database, update vectors asynchronously when employee data changes, and query top-k matches using vector indexes.

**Q: How would you protect sensitive employee data in AI prompts?**
A: Apply role-based filtering before retrieval, minimize prompt data, redact unnecessary PII, log access, and avoid sending salary or private data unless explicitly required.

## Java Basics You May Be Asked

**Q: What is OOP?**
A: Object-oriented programming organizes code around objects. Main concepts are encapsulation, inheritance, polymorphism, and abstraction.

**Q: What is the difference between interface and abstract class?**
A: Interfaces define contracts and support multiple implementation. Abstract classes can hold shared state and partial implementation.

**Q: What are Java streams?**
A: Streams process collections declaratively using operations like map, filter, sorted, and collect.

**Q: What is exception handling?**
A: Exception handling manages runtime errors with try/catch or centralized handlers. In this project, API exceptions become structured HTTP responses.

## Questions to Ask the Interviewer

- How does your team currently use AI in internal tools?
- What are your expectations for backend testing and API documentation?
- Are you using vector databases or planning to add semantic search?
- How do you manage security and compliance for employee data?
