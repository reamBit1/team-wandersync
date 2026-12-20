# State Diagram: Trip Lifecycle

**Epic:** E7 Trip lifecycle · **Requirements:** FR-12, FR-25, FR-38 · **Documentation:** FR-DOC-03

```mermaid
stateDiagram-v2
    direction TB

    [*] --> Draft : User creates trip (becomes Admin)

    Draft --> Active : Admin starts trip
    Active --> Settling : Admin starts settlement
    Settling --> Archived : Admin archives trip
    Archived --> [*]

    note right of Draft
        Invite members
        Plan itinerary
    end note

    note right of Active
        Log, edit, delete expenses
        Edit itinerary, polls, packing
    end note

    note right of Settling
        No new expenses (FR-25)
        No edits or deletes (FR-38)
        View settlement, mark payments paid
    end note

    note right of Archived
        Read-only history
    end note
```

## States

| State | Meaning | What is allowed |
|---|---|---|
| **Draft** | Trip created, being set up | Invite members, plan itinerary |
| **Active** | Trip is happening | Everything, including logging, editing and deleting expenses |
| **Settling** | Trip is over, money is being settled | Expenses are frozen (FR-25, FR-38); members view suggestions and mark payments paid |
| **Archived** | Trip is closed | Read-only |

## Transitions

| From → To | Trigger | Who |
|---|---|---|
| (start) → Draft | Create trip | Any logged-in user, who becomes Admin |
| Draft → Active | Start trip | Admin only (business rule 4) |
| Active → Settling | Start settlement | Admin only |
| Settling → Archived | Archive trip | Admin only |

## Open questions for the team

1. Can a trip go back from **Settling** to **Active** (for example, a forgotten expense)? The SRS doesn't say.
2. Should **Archived** be allowed only when every balance is zero?
