# WanderSync: Class Diagram (Version 1, Core Structure)

This is the version 1 class diagram. Further SRS revisions will result in changes in this diagram.

```mermaid
classDiagram
    class User {
        +Long id
        +String name
        +String email
    }

    class Trip {
        +Long id
        +String name
        +String destination
        +LocalDate startDate
        +LocalDate endDate
        +String inviteCode
        +TripStatus status
        +changeStatus()
    }

    class Membership {
        +Long id
        +Role role
    }

    class ItineraryItem {
        +Long id
        +LocalDate date
        +String title
    }

    class Expense {
        +Long id
        +String description
        +long amountPaisa
    }

    class ExpenseShare {
        +Long id
        +long sharePaisa
    }

    class Poll {
        +Long id
        +String question
        +LocalDateTime deadline
    }

    class PackingItem {
        +Long id
        +String name
    }

    class Role {
        <<enumeration>>
        ADMIN
        MEMBER
    }

    class TripStatus {
        <<enumeration>>
        DRAFT
        ACTIVE
        SETTLING
        ARCHIVED
    }

    class TripController {
        +createTrip(form)
    }

    class TripService {
        +createTrip(tripForm, userId)
    }

    class TripRepository {
        <<interface>>
        +save(trip)
    }

    class MembershipRepository {
        <<interface>>
        +save(membership)
    }

    class ExpenseService {
        +addExpense()
    }

    class SettlementService {
        +calculateBalances()
        +suggestSettlements()
    }

    class SplitStrategy {
        <<interface>>
        +split()
    }
    class EqualSplit
    class ExactSplit
    class PercentSplit

    User "1" --> "0..*" Membership : has
    Trip "1" --> "1..*" Membership : has
    Membership --> Role
    Trip --> TripStatus
    Trip "1" --> "0..*" ItineraryItem : contains
    Trip "1" --> "0..*" Poll : contains
    Trip "1" --> "0..*" PackingItem : contains
    Trip "1" --> "0..*" Expense : contains
    User "1" --> "0..*" Expense : pays
    Expense "1" --> "1..*" ExpenseShare : divided into

    TripController --> TripService
    TripService --> TripRepository
    TripService --> MembershipRepository
    TripRepository ..> Trip : saves
    MembershipRepository ..> Membership : saves

    ExpenseService --> SplitStrategy
    SplitStrategy <|.. EqualSplit
    SplitStrategy <|.. ExactSplit
    SplitStrategy <|.. PercentSplit
    SettlementService ..> Expense : reads
```

## How to read it

1. **Entities (top):** a User joins a Trip through a Membership, which holds the role. A Trip contains itinerary items, polls, packing items, and expenses.
2. **Layers (bottom left):** the controller calls the service, and the service calls the repositories. This is the same chain as the create-trip sequence diagram.
3. **Strategy pattern (bottom right):** `SplitStrategy` has three implementations (equal, exact, percent), which supports the "Split expense" use case.
4. **Settlement:** `SettlementService` reads the expenses and suggests who pays whom.

## Glossary

- **Enumeration (enum):** a fixed list of allowed values for a field, such as `Role` being only `ADMIN` or `MEMBER`.
- **Interface:** a contract listing methods that other classes must provide, such as `SplitStrategy.split()`.
- **Multiplicity:** how many objects can be linked. `1` means exactly one, and `0..*` means zero or more.

## Matches with other diagrams

| Diagram | What matches |
|---|---|
| Sequence (create trip) | `TripController`, `TripService.createTrip(tripForm, userId)`, `TripRepository.save`, `MembershipRepository.save`, and the ADMIN `Membership` |
| State (trip lifecycle) | The `TripStatus` enum has the same four states, and `Trip.changeStatus()` is the transition |
| Use case | Trip setup uses `Trip`, `Membership`, and `Role`. Itinerary, voting, and packing use their own classes. Expenses and settlement use `Expense`, `SplitStrategy`, and `SettlementService` |

## Left out on purpose

`Vote`, `PollOption`, the `Transaction` result class, the other controllers and services, and extra fields. These belong in the detailed domain model.

## Rule

Class and method names here must match the Java code exactly. If a name changes in the code, update this diagram too.
