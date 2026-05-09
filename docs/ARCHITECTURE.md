# Architecture Document

## Architecture Style

The project uses a microservice-style backend and a React single-page frontend.

```text
React Frontend
     |
     v
Spring Cloud API Gateway :8080
     |
     +--> Auth Service :8081  --> H2 Auth DB
     +--> Item Service :8082  --> H2 Item DB
     +--> Claim Service :8083 --> H2 Claim DB
                         |
                         +--> calls Item Service when claim is approved
```

## Components

### React Frontend

- Login/signup screen
- Dashboard cards
- Item list and filters
- Report lost/found item form
- Claim submission modal
- Admin claim approval screen

### API Gateway

Routes frontend API calls to appropriate backend services.

- `/auth/**` -> Auth Service
- `/items/**` -> Item Service
- `/claims/**` -> Claim Service

### Auth Service

Handles signup, login, user roles, and simulated token response.

### Item Service

Handles lost/found item reports, filters, status updates, and item dashboard counts.

### Claim Service

Handles claim creation and admin approval/rejection. On approval, it invokes the item service to mark the item as claimed.

## Important Assumptions

- Passwords are stored in plain text only for academic prototype simplicity. A production system should use BCrypt.
- Token-based login is simulated as allowed by the assignment brief.
- Role checks are handled mainly in the frontend for prototype demonstration. Production systems should enforce roles on backend endpoints.
- H2 databases are used to make evaluation easier. They can be replaced with MySQL/PostgreSQL.

## Frontend Component Hierarchy

```text
App
 ├── Auth
 ├── Dashboard Cards
 ├── Items
 │    └── Claim Modal
 ├── ReportForm
 └── AdminClaims
```
