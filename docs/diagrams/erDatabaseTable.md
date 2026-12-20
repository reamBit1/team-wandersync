# WanderSync: Database Schema (ER Diagram)

This Entity-Relationship Diagram (ERD) shows the database tables and the relationships between them.

```mermaid
erDiagram
    USERS ||--o{ MEMBERSHIPS : has
    TRIPS ||--|{ MEMBERSHIPS : has
    TRIPS ||--o{ ITINERARY_ITEMS : contains
    TRIPS ||--o{ POLLS : contains
    TRIPS ||--o{ PACKING_ITEMS : contains
    TRIPS ||--o{ EXPENSES : contains
    USERS ||--o{ EXPENSES : pays
    EXPENSES ||--|{ EXPENSE_SHARES : "divided into"
    USERS ||--o{ EXPENSE_SHARES : owes

    USERS {
        bigint id PK
        varchar name
        varchar email
        varchar password_hash
    }
    TRIPS {
        bigint id PK
        varchar name
        varchar destination
        date start_date
        date end_date
        varchar invite_code
        varchar status
    }
    MEMBERSHIPS {
        bigint id PK
        bigint user_id FK
        bigint trip_id FK
        varchar role
    }
    ITINERARY_ITEMS {
        bigint id PK
        bigint trip_id FK
        date item_date
        varchar title
    }
    POLLS {
        bigint id PK
        bigint trip_id FK
        varchar question
        datetime deadline
    }
    PACKING_ITEMS {
        bigint id PK
        bigint trip_id FK
        varchar name
    }
    EXPENSES {
        bigint id PK
        bigint trip_id FK
        bigint payer_id FK
        varchar description
        bigint amount_paisa
    }
    EXPENSE_SHARES {
        bigint id PK
        bigint expense_id FK
        bigint user_id FK
        bigint share_paisa
    }
```

## How to read it

- Each block is a **database table**.
- Each line inside a block is a **column** with its type.
- `PK` = Primary Key (unique row ID).
- `FK` = Foreign Key (points to another table).
- Lines between tables show relationships using crow's-foot symbols:
  - `||` = exactly one
  - `o{` = zero or many
  - `|{` = one or many

Example: `USERS ||--o{ MEMBERSHIPS` means one user can have zero or many memberships; each membership belongs to exactly one user.

## Tables

| Table | Purpose |
|---|---|
| `USERS` | Account data: name, email, hashed password |
| `TRIPS` | Trip details and lifecycle `status` |
| `MEMBERSHIPS` | Links users to trips with a `role` (ADMIN/MEMBER) |
| `ITINERARY_ITEMS` | Day-by-day itinerary entries for a trip |
| `POLLS` | Polls for group decisions, with deadline |
| `PACKING_ITEMS` | Packing checklist items for a trip |
| `EXPENSES` | Expense records, paid by `payer_id` |
| `EXPENSE_SHARES` | Per-user share of an expense (who owes what) |

## Relationships

| Relationship | Meaning |
|---|---|
| USERS → MEMBERSHIPS | One user has many memberships |
| TRIPS → MEMBERSHIPS | One trip has one or more memberships |
| TRIPS → ITINERARY_ITEMS | One trip has many itinerary items |
| TRIPS → POLLS | One trip has many polls |
| TRIPS → PACKING_ITEMS | One trip has many packing items |
| TRIPS → EXPENSES | One trip has many expenses |
| USERS → EXPENSES | One user pays many expenses |
| EXPENSES → EXPENSE_SHARES | One expense is divided into one or more shares |
| USERS → EXPENSE_SHARES | One user owes many shares |

## How it maps to the class diagram

| Class | Table |
|---|---|
| User | `USERS` |
| Trip | `TRIPS` |
| Membership | `MEMBERSHIPS` |
| ItineraryItem | `ITINERARY_ITEMS` |
| Poll | `POLLS` |
| PackingItem | `PACKING_ITEMS` |
| Expense | `EXPENSES` |
| ExpenseShare | `EXPENSE_SHARES` |

