# API Documentation

Base URL through gateway: `http://localhost:8080`

## Auth Service

### POST `/auth/signup`
Creates a new user.

```json
{
  "name": "Admin User",
  "email": "admin@campus.edu",
  "password": "admin123",
  "role": "ADMIN"
}
```

### POST `/auth/login`
Logs in a user and returns a simulated token.

```json
{
  "email": "admin@campus.edu",
  "password": "admin123"
}
```

Response:

```json
{
  "id": 1,
  "name": "Admin User",
  "email": "admin@campus.edu",
  "role": "ADMIN",
  "token": "TOKEN-ADMIN-1"
}
```

## Item Service

### POST `/items`
Creates a lost or found item report.

```json
{
  "title": "Black Scientific Calculator",
  "category": "Electronics",
  "description": "Casio calculator found near library desk",
  "location": "Central Library",
  "type": "FOUND",
  "reportedByEmail": "student@campus.edu",
  "reportedByName": "Student User"
}
```

### GET `/items`
Lists items. Optional query parameters:

- `q`
- `type`: LOST or FOUND
- `status`: OPEN or CLAIMED
- `category`

Example: `/items?type=FOUND&status=OPEN&q=calculator`

### GET `/items/{id}`
Returns a single item.

### PUT `/items/{id}/status`
Updates item status. Used by admin workflow.

```json
{ "status": "CLAIMED" }
```

### DELETE `/items/{id}`
Deletes an item report.

### GET `/items/dashboard`
Returns summary counts.

## Claim Service

### POST `/claims`
Creates an ownership claim.

```json
{
  "itemId": 1,
  "claimantEmail": "student@campus.edu",
  "claimantName": "Student User",
  "proofText": "The calculator has my initials AP on the back cover."
}
```

### GET `/claims`
Lists claims. Optional parameter: `status=PENDING`.

### PUT `/claims/{id}/decision`
Admin approves or rejects a claim.

```json
{
  "status": "APPROVED",
  "adminComment": "Proof matched."
}
```

When a claim is approved, the claim service calls the item service and updates the item status to `CLAIMED`.
