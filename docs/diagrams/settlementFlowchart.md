# WanderSync: Settlement Flowchart

This flowchart shows how the system calculates who owes whom and suggests the minimum number of payments to settle a trip.

```mermaid
flowchart TD
    Start(["Member opens settlement page"]) --> A["Load all expenses and shares of the trip"]
    A --> B["Calculate net balance per member: paid minus owed"]
    B --> C{"All balances zero?"}
    C -- Yes --> D["Show: everyone is settled"]
    C -- No --> E["Pick largest debtor and largest creditor"]
    E --> F["Payment = smaller of the two amounts"]
    F --> G["Record suggested payment and update both balances"]
    G --> H{"Any balance left?"}
    H -- Yes --> E
    H -- No --> I["Show suggested payments, at most n-1"]
    D --> End(["End"])
    I --> End
```

## How to read it

- **Ovals / rounded boxes** = start and end points.
- **Rectangles** = actions or steps.
- **Diamonds** = decisions (yes/no branches).
- **Arrows** = flow direction.

## General flow

1. A member opens the settlement page.
2. The system loads all expenses and their shares for the trip.
3. It calculates each member's net balance: total paid minus total owed.
4. If all balances are zero, it shows that everyone is already settled and ends.
5. Otherwise, it picks the largest debtor and the largest creditor.
6. It suggests a payment equal to the smaller of the two amounts.
7. It records the suggested payment and updates both balances.
8. It repeats until no balances remain.
9. It shows the suggested payments — at most `n-1` payments for `n` members.
10. End.
