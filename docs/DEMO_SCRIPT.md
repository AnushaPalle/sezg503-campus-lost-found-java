# Demonstration Video Script

Recommended video length: 5 to 8 minutes.

## 1. Introduction

Explain the problem: lost and found processes in colleges are usually manual and unstructured.

Introduce the solution: Campus Lost & Found Portal using React frontend and Java Spring Boot microservices.

## 2. Architecture Walkthrough

Show folders:

- `frontend` for React JS
- `backend/api-gateway`
- `backend/auth-service`
- `backend/item-service`
- `backend/claim-service`
- `docs`

Explain that each service has its own database and REST APIs.

## 3. Run the Application

Run:

```bash
docker compose up --build
```

Open:

```text
http://localhost:5173
```

## 4. Workflow Demo

1. Signup as ADMIN.
2. Signup/login as STUDENT.
3. Report a found item.
4. Search/filter the item list.
5. Submit a claim with ownership proof.
6. Login as ADMIN.
7. Open Admin Claims page.
8. Approve the claim.
9. Show the item status changing to CLAIMED.

## 5. Documentation Demo

Briefly show:

- API documentation
- DB schema
- Architecture document
- AI usage log template

## 6. Closing

Mention learning outcomes:

- React state management
- Java REST APIs
- Microservice routing
- Database-per-service design
- AI-assisted debugging/refactoring
