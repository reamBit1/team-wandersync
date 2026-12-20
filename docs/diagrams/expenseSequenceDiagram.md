# WanderSync: Sequence Diagram (Add Expense)

This diagram shows how an expense is added to a trip, how the split strategy is applied, and how the expense and its shares are saved.

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant B as Browser
    participant C as TripController
    participant S as ExpenseService
    participant SS as SplitStrategy
    participant TR as TripRepository
    participant DB as MySQL

    U->>B: Fill expense form and click Save
    B->>C: POST /trips/id/expenses
    C->>S: addExpense(expenseForm, userId)
    S->>S: Check user is a member and trip is not Settling or Archived
    alt Invalid input or trip locked
        S-->>C: throws ValidationException
        C-->>B: Show form again with error message
    else Valid input
        S->>SS: split(totalPaisa, participants)
        SS-->>S: list of ExpenseShare
        S->>S: Build Expense with its shares and add it to the Trip
        S->>TR: save(trip)
        TR->>DB: INSERT INTO expenses and expense_shares
        DB-->>TR: saved rows
        TR-->>S: saved Trip
        S-->>C: Expense
        C-->>B: Redirect to the trip's expense list
        B-->>U: Show updated list
    end
```

## How to read it

- **Top row (lifelines):** the actor, browser, controller, service, split strategy, repository, and database involved in the flow.
- **Arrows:** solid arrows are calls/requests; dashed arrows are responses.
- **Numbers:** `autonumber` labels each step in order.
- **`alt ... else ... end`:** a branching point. The first branch handles invalid input or a locked trip; the second handles valid input.

## General flow

1. **User submits the expense form** in the browser.
2. **Browser calls `TripController`** via `POST /trips/id/expenses`.
3. **Controller calls `ExpenseService.addExpense(expenseForm, userId)`**.
4. **Service validates** that the user is a member and the trip is not in `Settling` or `Archived`.
5. **If invalid or locked:** the service throws `ValidationException`; the browser shows the form again with an error.
6. **If valid:**
   - The service calls `SplitStrategy.split(totalPaisa, participants)`.
   - The strategy returns a list of `ExpenseShare`.
   - The service builds the `Expense` with its shares and adds it to the `Trip`.
   - The service saves the trip through `TripRepository`.
   - The repository inserts rows into `expenses` and `expense_shares` in MySQL.
   - The service returns the saved `Expense` to the controller.
   - The controller redirects the browser to the trip's expense list.
   - The browser shows the updated list to the user.

## Match with other diagrams

| Diagram | What matches |
|---|---|
| Class diagram | `TripController`, `ExpenseService`, `SplitStrategy`, `TripRepository`, `Expense`, `ExpenseShare` |
| State diagram | The check that the trip is not `Settling` or `Archived` matches the locked states in the trip lifecycle |
| Use case | "Log expense" and "Split expense" |
