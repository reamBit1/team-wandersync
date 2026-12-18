```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant B as Browser
    participant C as TripController
    participant S as TripService
    participant TR as TripRepository
    participant MR as MembershipRepository
    participant DB as MySQL

    U->>B: Fill form and click "Create trip"
    B->>C: POST /trips (name, destination, startDate, endDate, currency)
    C->>S: createTrip(tripForm, userId)

    alt Invalid input (empty name, end date before start date)
        S-->>C: throws ValidationException
        C-->>B: Show form again with error message
    else Valid input
        S->>S: Build Trip object and generate inviteCode
        S->>TR: save(trip)
        TR->>DB: INSERT INTO trips table DB
        DB-->>TR: trip's ID returned from DB
        TR-->>S: saved Trip
        S->>MR: save(new Membership(user, trip, ADMIN))
        MR->>DB: INSERT INTO memberships DB table
        DB-->>MR: saved row feedback
        Note over DB: Member's role | TripID | Username stored.
        MR-->>S: saved Membership
        S-->>C: Trip (with id)
        C-->>B: Redirect to /trips/id
        B-->>U: Show the new trip page
    end
    ```
