# Database Schema

Each Java microservice owns its own H2 database. This follows the database-per-service pattern.

## Auth Service Database

### `users`
| Column | Type | Description |
|---|---|---|
| id | Long | Primary key |
| name | String | User name |
| email | String | Unique login email |
| password | String | Demo password, plain text for academic prototype only |
| role | String | STUDENT, STAFF, ADMIN |

## Item Service Database

### `lost_found_item`
| Column | Type | Description |
|---|---|---|
| id | Long | Primary key |
| title | String | Item title |
| category | String | Category such as Electronics, Books, ID Card |
| description | Text | Detailed item description |
| location | String | Location lost/found |
| type | String | LOST or FOUND |
| status | String | OPEN or CLAIMED |
| reported_by_email | String | Reporter email |
| reported_by_name | String | Reporter name |
| reported_at | LocalDateTime | Report timestamp |

## Claim Service Database

### `claim`
| Column | Type | Description |
|---|---|---|
| id | Long | Primary key |
| item_id | Long | Item ID from item service |
| claimant_email | String | Claimant email |
| claimant_name | String | Claimant name |
| proof_text | Text | Ownership proof |
| status | String | PENDING, APPROVED, REJECTED |
| admin_comment | String | Admin decision comment |
| created_at | LocalDateTime | Claim creation timestamp |
| decided_at | LocalDateTime | Decision timestamp |

## Relationships

- `claim.item_id` logically references `lost_found_item.id`.
- No foreign key is enforced across services because each service owns a separate database.
