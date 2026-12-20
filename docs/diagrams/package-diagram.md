# Package Diagram: WanderSync

**Epic:** E12/E13 Documentation & Verification (FR-DOC-03) · **Supports:** NFR-08 (layered code)
**Base package:** `com.wandersync`

```mermaid
flowchart TB
    subgraph APP["com.wandersync"]
        direction TB

        subgraph CTRL["📦 controller (web)"]
            C1["AuthController"]
            C2["DashboardController"]
            C3["ProfileController"]
            C4["TripController"]
            C5["ExpenseController"]
        end

        subgraph SVC["📦 service"]
            S1["UserService"]
            S2["TripService"]
            S3["ExpenseService"]
            S4["SettlementService"]
        end

        subgraph STRAT["📦 strategy"]
            ST0["«interface» SplitStrategy"]
            ST1["EqualSplitStrategy"]
            ST2["ExactSplitStrategy"]
            ST3["PercentageSplitStrategy"]
        end

        subgraph REPO["📦 repository"]
            R1["UserRepository"]
            R2["TripRepository"]
            R3["MembershipRepository"]
            R4["ExpenseRepository"]
        end

        subgraph MODEL["📦 model"]
            M1["User"]
            M2["Trip"]
            M3["Membership"]
            M4["Expense"]
            M5["ExpenseShare"]
        end
    end

    CTRL -- "«use»" --> SVC
    SVC -- "«use»" --> REPO
    SVC -- "«use»" --> STRAT
    SVC -- "«use»" --> MODEL
    STRAT -- "«use»" --> MODEL
    REPO -- "«use»" --> MODEL
    CTRL -. "«use» (view data)" .-> MODEL
```

## Package responsibilities

| Package | Responsibility | Talks to |
|---|---|---|
| `controller` | Handles HTTP requests, validates forms, returns Thymeleaf pages | `service` |
| `service` | Business rules (membership checks, balances, trip status rules) | `repository`, `strategy`, `model` |
| `strategy` | One class per split type, so a new split type does not change `ExpenseService` (Strategy pattern, FR-08) | `model` |
| `repository` | Spring Data JPA interfaces, database access only | `model` |
| `model` | JPA entities mapped to the Flyway tables | — |

**Rule:** dependencies only point downward. A controller never calls a repository directly.

> Note: in the current code, `User` and `UserRepository` sit directly in `com.wandersync`, and controllers are in `web`. Moving them into `model`, `repository` and `controller` would match this diagram.
