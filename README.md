# SE ZG503 Full Stack Application Development Assignment

## Campus Lost & Found Portal

This repository contains a full-stack web application developed with:

- **Frontend:** React JS + Vite
- **Backend:** Java 17, Spring Boot 3, Spring Data JPA
- **Architecture:** Microservices with API Gateway
- **Database:** H2 file databases for persistence in each service
- **API style:** REST APIs

## Problem Statement

College campuses frequently have lost items such as ID cards, books, electronics, lab items, keys, and bags. These are usually reported using notice boards, informal WhatsApp groups, or manual registers. This causes duplicated reports, poor tracking, and difficulty verifying ownership.

The **Campus Lost & Found Portal** enables students and staff to report lost or found items, search available reports, raise ownership claims, and allows administrators to approve or reject claims after verification.

## Core Features

1. **User Authentication and Roles**
   - Signup and login
   - Roles: STUDENT, STAFF, ADMIN
   - Simulated token-based login

2. **Lost and Found Item Management**
   - Add lost/found items
   - View all item reports
   - Search/filter by category, status, and keyword
   - Admin can update item status

3. **Claim Workflow**
   - Users can claim found items
   - Claim requires proof/description
   - Admin can approve or reject claims
   - Approved claim marks the item as CLAIMED

4. **Dashboard**
   - Total items
   - Open found items
   - Pending claims
   - Claimed items

5. **Microservice Architecture**
   - API Gateway service
   - Auth service
   - Item service
   - Claim service

## Folder Structure

```text
frontend/                 React JS frontend
backend/
  api-gateway/            Spring Cloud Gateway
  auth-service/           User signup/login service
  item-service/           Lost/found item CRUD service
  claim-service/          Claim workflow service
docs/                     Documentation and submission material
```

## How to Run

### Option 1: Docker Compose

```bash
docker compose up --build
```

Open the app at:

```text
http://localhost:5173
```

### Option 2: Manual Run

Start backend services in separate terminals:

```bash
cd backend/auth-service && mvn spring-boot:run
cd backend/item-service && mvn spring-boot:run
cd backend/claim-service && mvn spring-boot:run
cd backend/api-gateway && mvn spring-boot:run
```

Start frontend:

```bash
cd frontend
npm install
npm run dev
```

## Default Ports

| Component | Port |
|---|---:|
| React frontend | 5173 |
| API Gateway | 8080 |
| Auth service | 8081 |
| Item service | 8082 |
| Claim service | 8083 |

## Suggested Demo Login

Create an admin user using signup:

```json
{
  "name": "Admin User",
  "email": "admin@campus.edu",
  "password": "admin123",
  "role": "ADMIN"
}
```

Then create a normal student user:

```json
{
  "name": "Student User",
  "email": "student@campus.edu",
  "password": "student123",
  "role": "STUDENT"
}
```

## Submission Checklist

- Upload this complete repository to a public GitHub repository.
- Upload documentation files from `docs/` to LMS.
- Record demo video using `docs/DEMO_SCRIPT.md`.
- Upload demo video to Google Drive and share access with BITS email IDs.
- Personalize `docs/AI_USAGE_LOG_TEMPLATE.md` before submission.
