# Use Case Diagram: WanderSync

**Epic:** E12/E13 Documentation & Verification (FR-DOC-03) · **Covers:** E1–E9
**Actors:** Guest, Member, Admin (an Admin is a Member with extra rights)

```mermaid
flowchart LR
    Guest(["👤 Guest"])
    Member(["👤 Member"])
    Admin(["👤 Admin"])

    subgraph WS["WanderSync System"]
        direction TB

        subgraph ACC["Accounts (E1)"]
            UC1(["Register"])
            UC2(["Log in / Log out"])
            UC3(["Edit display name"])
        end

        subgraph TRIP["Trip setup & membership (E2)"]
            UC4(["Join trip via invite link"])
            UC5(["Create trip"])
            UC6(["View trip & member list"])
            UC7(["Generate / revoke invite link"])
            UC8(["Remove member"])
        end

        subgraph ITIN["Itinerary (E3)"]
            UC9(["Add / edit / delete itinerary item"])
            UC10(["View itinerary by day"])
        end

        subgraph EXP["Expenses & settlement (E4, E5)"]
            UC11(["Log expense"])
            UC12(["Split expense: equal / exact / %"])
            UC13(["View balances"])
            UC14(["View settlement suggestions"])
            UC15(["Mark payment as paid"])
            UC16(["Edit / delete any expense"])
        end

        subgraph POLL["Voting (E6)"]
            UC17(["Create poll"])
            UC18(["Vote in poll"])
            UC19(["Cancel poll"])
        end

        subgraph LIFE["Trip lifecycle (E7)"]
            UC20(["Change trip status"])
        end

        subgraph PACK["Packing (E8)"]
            UC21(["Manage packing checklist"])
        end
    end

    Guest --- UC1
    Guest --- UC2
    Guest --- UC4

    Member --- UC2
    Member --- UC3
    Member --- UC5
    Member --- UC6
    Member --- UC9
    Member --- UC10
    Member --- UC11
    Member --- UC13
    Member --- UC14
    Member --- UC15
    Member --- UC17
    Member --- UC18
    Member --- UC21

    Admin -. "is a" .-> Member
    Admin --- UC7
    Admin --- UC8
    Admin --- UC16
    Admin --- UC19
    Admin --- UC20

    UC4 -. "«include»" .-> UC2
    UC11 -. "«include»" .-> UC12
    UC14 -. "«include»" .-> UC13
```

## Notes

- **Guest** must log in or register before joining a trip (FR-15), shown as `Join trip` «include» `Log in`.
- **Admin** inherits every Member use case ("is a" arrow) and adds the Admin-only ones (business rule 4).
- Whoever creates a trip becomes its Admin (FR-02).
- Mermaid has no native UML use-case diagram, so a flowchart is used: rounded boxes are use cases, the outer box is the system boundary.
