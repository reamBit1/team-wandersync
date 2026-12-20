# WanderSync: Software Requirements Specification (SRS)

**Version:** 1.1

---

## 1. Introduction

### 1.1 Purpose
This document defines what WanderSync must do and the qualities it must have. It is the shared reference for the team, the course instructor, and future contributors. It describes what the system does, not how it is built (design lives in the Design Document).

### 1.2 Product scope
WanderSync is a lightweight collaborative web platform for group trips. It combines a shared day-by-day itinerary, group voting, and an expense settlement engine in one dashboard. It is built as a Software Engineering course project with the long-term goal of becoming a SaaS product.

### 1.3 Definitions

| Term | Meaning |
|---|---|
| Admin | The member who created the trip and manages members and settlement |
| Member | A user who has joined a trip |
| Guest | A person with an invite link who has not yet joined |
| Net balance | Total a member has paid minus the total they owe, per trip |
| Settlement | The set of payments that clears all balances |
| Paisa | Smallest currency unit. All money is stored as integer paisa |
| MVP | The minimum product that delivers the core value |
| Payer | The member who paid an expense up front |
| Participant | A member who shares the cost of an expense |
| Share | The amount, in paisa, that one participant owes for one expense |
| Split type | How an expense is divided: equal, exact, or percentage |
| Story points | A relative estimate of effort for a user story, agreed at planning |

### 1.4 References
- WanderSync Project Proposal and Development Pipeline (October 2026)
- Product Backlog (GitHub Projects board)
- Design Document and UML diagrams (to be written)

---

## 2. Overall Description

### 2.1 Problem being solved
Groups use disconnected tools (WhatsApp, Maps, Sheets, Splitwise). Decisions drag on, shared expenses create confusing cross-payments, and many apps fail when mobile signal drops.

### 2.2 User classes

| User | Description | Key needs |
|---|---|---|
| Trip Admin | Creates and runs the trip | Invite people, manage roles, close settlement |
| Trip Member | Participant in a trip | View and edit itinerary, log expenses, vote |
| Guest | Invited, not yet joined | Join quickly through a link |
| Instructor (stakeholder) | Evaluates process and quality | Evidence of requirements, design, testing |
| Future creators and operators (stakeholder) | Potential SaaS customers | Not served in this semester |

### 2.3 Operating environment
- Modern mobile and desktop browsers, mobile-first design
- Server: Java 17, Spring Boot, MySQL, deployed with Docker on a free-tier host
- Must remain usable on slow (3G) connections

### 2.4 Constraints
- One technology stack, chosen and not mixed (Java, Spring Boot, Thymeleaf, MySQL)
- Team of three with no prior full project experience
- Free-tier hosting limits
- Timeline: TBC. The proposal plans 14 weeks, but the team has indicated under one month. The MoSCoW priorities below assume the shorter timeline. Confirm at the first planning session.

### 2.5 Assumptions and dependencies
- Users have a smartphone or laptop with a browser
- Invite links are shared through an external channel such as WhatsApp
- All amounts in a trip use a single currency (default PKR)
- Settlement is advisory only. The app suggests who pays whom but does not move money

---

## 3. Functional Requirements

Priority uses MoSCoW (Must, Should, Could, Won't). Epic links each requirement to the backlog. Status is one of Proposed, Agreed, Implemented, Verified, or Dropped.

### 3.1 Accounts and authentication (Epic E1)

| ID | Requirement | Priority | Status |
|---|---|---|---|
| FR-01 | The system shall let a user register, log in, and log out | Must | Agreed |
| FR-13 | The system shall reject duplicate emails and weak passwords with a clear message | Must | Proposed |
| FR-14 | The system shall let a user view and edit their display name | Should | Proposed |

### 3.2 Trip setup and membership (Epic E2)

| ID | Requirement | Priority | Status |
|---|---|---|---|
| FR-02 | The system shall let a user create a trip with name, destination, and dates | Must | Agreed |
| FR-03 | The system shall let an Admin generate an invite link that lets others join | Must | Agreed |
| FR-15 | The system shall require a guest to log in or register before joining through a link | Must | Proposed |
| FR-16 | The system shall let an Admin remove a member and view the member list with roles | Must | Proposed |
| FR-17 | The system shall let an Admin revoke or regenerate an invite link, and shall show an error for expired or invalid links | Should | Proposed |
| FR-18 | The system shall allow only trip members to see that trip's data | Must | Proposed |

### 3.3 Collaborative itinerary (Epic E3)

| ID | Requirement | Priority | Status |
|---|---|---|---|
| FR-04 | The system shall let members add, edit, and delete itinerary items (title, time, notes) per day | Must | Agreed |
| FR-19 | The system shall display itinerary items grouped by day and ordered by time | Must | Proposed |
| FR-27 | The system shall automatically generate itinerary days from the trip start date and end date | Should | Proposed |
| FR-28 | The system shall automatically refresh itinerary updates within 30 seconds so members can see recent changes without manually reloading the page | Could | Proposed |
| FR-29 | The system shall allow members to attach images to itinerary activities, subject to file type and size validation | Could | Proposed |

### 3.4 Expenses (Epic E4)

| ID | Requirement | Priority | Status |
|---|---|---|---|
| FR-07 | The system shall let a member log an expense with payer, amount, participants, and split type | Must | Agreed |
| FR-08 | The system shall support equal, exact, and percentage splits | Must | Agreed |
| FR-20 | The system shall reject an exact split whose parts do not equal the total, and a percentage split that does not total 100% | Must | Proposed |
| FR-21 | The system shall distribute rounding remainders deterministically so that shares always sum to the total | Must | Proposed |
| FR-22 | The system shall let the expense creator or an Admin edit or delete an expense | Should | Proposed |
| FR-32 | The system shall require a non-empty description and an amount greater than zero to save an expense, and shall show a clear error message otherwise | Must | Proposed |
| FR-33 | The system shall accept only members of the same trip as payer and participants, and shall require at least one participant | Must | Proposed |
| FR-34 | The system shall list a trip's expenses newest first, showing description, payer, amount, and date | Must | Proposed |
| FR-35 | The system shall show the split type and each participant's share when an expense is opened | Should | Proposed |
| FR-36 | The system shall recalculate member balances immediately whenever an expense is created, edited, or deleted | Must | Proposed |
| FR-37 | The system shall accept percentages with up to two decimal places and, where an amount does not divide evenly, shall give each leftover paisa to participants one at a time in ascending member ID order | Must | Proposed |
| FR-38 | The system shall block editing and deleting expenses once a trip is Settling or Archived | Should | Proposed |

### 3.5 Balances and settlement (Epic E5)

| ID | Requirement | Priority | Status |
|---|---|---|---|
| FR-09 | The system shall show each member's net balance | Must | Agreed |
| FR-10 | The system shall suggest a set of settlement transactions using a greedy min-cash-flow method, producing at most n-1 transactions | Must | Agreed |
| FR-23 | The system shall let members mark a suggested payment as paid | Could | Proposed |
| FR-39 | The system shall show each member whether they "get" or "owe" an amount in the trip currency, and shall show every member's net balance to all trip members | Must | Proposed |
| FR-40 | The system shall derive balances and settlement suggestions from the stored expenses every time they are requested, so that totals cannot drift out of date | Must | Proposed |
| FR-41 | The system shall show each suggested payment as payer, receiver, and amount, and shall return identical suggestions for identical data | Must | Proposed |
| FR-42 | The system shall show an "everyone is settled" message when all balances are zero | Should | Proposed |
| FR-43 | The system shall record who marked a suggested payment as paid and when, shall show remaining balances after recorded payments without changing any expense, and shall let an Admin undo a recorded payment | Could | Proposed |

### 3.6 Change Tracking & Collaboration (Epic E11)

| ID | Requirement | Priority | Status |
|---|---|---|---|
| FR-30 | The system shall publish trip-change events when itinerary items or expenses are created, updated, or deleted | Should | Proposed |
| FR-30.1 | The system shall maintain a chronological feed of trip activity | Should | Proposed |
| FR-30.2 | The system shall display change details including User, Action, Timestamp | Should | Proposed |

### 3.7 Voting (Epic E6)

| ID | Requirement | Priority | Status |
|---|---|---|---|
| FR-05 | The system shall let a member create a poll with two or more options and a deadline | Should | Agreed |
| FR-06 | The system shall add the winning option to the itinerary when the deadline passes | Should | Agreed |
| FR-24 | The system shall allow one vote per member per poll and define how ties are resolved (TBC) | Should | Proposed |
| FR-31 | The system shall allow an Admin to cancel an active poll | Should | Proposed |

### 3.8 Trip lifecycle (Epic E7)

| ID | Requirement | Priority | Status |
|---|---|---|---|
| FR-12 | The system shall move a trip through Draft, Active, Settling, and Archived states | Should | Agreed |
| FR-25 | The system shall block new expenses once a trip is Settling or Archived | Should | Proposed |

### 3.9 Packing checklist (Epic E8)

| ID | Requirement | Priority | Status |
|---|---|---|---|
| FR-11 | The system shall let members add packing items, assign them, and tick them off | Could | Agreed |

### 3.10 Offline Access (Epic E9)

| ID | Requirement | Priority | Status |
|---|---|---|---|
| FR-26 | The system shall cache the itinerary for read-only offline viewing | Could | Proposed |
| FR-26.1 | The system shall display an offline banner when a cached version is being viewed | Could | Proposed |
| FR-26.2 | The system shall refresh cached data automatically when connectivity is restored | Could | Proposed |

### 3.11 Quality Assurance & Deployment Requirements (Epic E10)

| ID | Requirement | Priority | Status |
|---|---|---|---|
| FR-D1 | The system shall cache the itinerary for read-only offline viewing | Could | Proposed |
| FR-D2 | The system shall display an offline banner when a cached version is being viewed | Could | Proposed |
| FR-D3 | The system shall refresh cached data automatically when connectivity is restored | Could | Proposed |
| FR-D4 | The system shall apply database schema changes through Flyway migration scripts | Must | Proposed |
| FR-D5 | The system shall store secrets using environment variables | Must | Proposed |
| FR-D6 | The system shall deploy application releases using Docker images | Must | Proposed |
| FR-D7 | The system shall support daily database backups | Must | Proposed |
| FR-D8 | The system shall allow full local execution using Docker Compose | Should | Proposed |

### 3.12 Document & Verification (Epic E12 & E13)

| ID | Requirement | Priority | Status |
|---|---|---|---|
| FR-DOC-01 | The project shall provide UAT test cases for all Must-priority requirements | Could | Proposed |
| FR-DOC-02 | The project shall maintain traceability between requirements, user stories, tests, and implementation | Must | Proposed |
| FR-DOC-03 | The project shall provide complete project documentation including SRS, Use Case Diagrams, Activity Diagrams, Final Report, Demo Video | Must | Proposed |

---

## 4. Non-Functional Requirements

| ID | Category | Requirement | How to verify |
|---|---|---|---|
| NFR-01 | Performance | Page load under 3 seconds on a 3G connection | Browser throttling test |
| NFR-02 | Performance | Settlement computed in under 1 second for 20 members | Automated timing test |
| NFR-03 | Security | Passwords hashed with bcrypt | Code review, unit test |
| NFR-04 | Security | Token-based authentication and role-based access control | Integration tests for forbidden access |
| NFR-05 | Security | All traffic over HTTPS in production | Deployment check |
| NFR-06 | Accuracy | Money stored as integer paisa, never floating point | Code review, unit tests |
| NFR-07 | Usability | Mobile-first, usable without training | Trial with real friends |
| NFR-08 | Maintainability | Layered code, at least 70% test coverage on core logic | JaCoCo report in CI |
| NFR-09 | Reliability | Daily database backups | Backup job evidence |
| NFR-10 | Portability | Runs from a local Docker setup as a demo fallback | Fresh-machine run |
| NFR-11 | Privacy (Proposed) | A user's trip and expense data is visible only to that trip's members, and a user can delete their account | Access tests |
| NFR-12 | Auditability (Proposed) | Schema changes tracked with Flyway migrations | Repository check |
| NFR-13 | Usability | The system shall display meaningful success, loading, empty-state, and error messages | UI walkthrough of loading, empty, success, and error states |
| NFR-14 | Responsive Design | The system shall function correctly on screens as narrow as 360 pixels without horizontal scrolling | Browser test at 360 px width |
| NFR-15 | Design Consistency | The interface shall follow a shared Figma Design System including standardized Colors, Typography, Components, Spacing | Design review against the Figma design system |
| NFR-16 | Accessibility | Interactive components shall remain usable on both desktop and mobile touch devices | Manual test on desktop and on a phone |
| NFR-17 | Accuracy | For every expense the shares must sum exactly to the total, and for every trip the net balances must sum to zero, including rounding edge cases such as 10000 paisa split three ways | Unit tests and repeated randomised tests on split and settlement logic |
| NFR-18 | Performance | Creating, editing, or deleting an expense and recalculating balances completes in under 2 seconds for a trip with 20 members and 200 expenses | Automated timing test |
| NFR-19 | Reliability | An expense change and its share records are saved together or not at all (single transaction) | Integration test that forces a failure mid-save |

---

## 5. External Interface Requirements

- **User interface:** Server-rendered pages (Thymeleaf) with responsive CSS, following the Figma prototype.
- **Software interfaces:** MySQL through Spring Data JPA. REST endpoints between browser scripts and controllers.
- **Communication:** HTTPS only. Secrets in environment variables, never in the repository.
- **Hardware:** None.

---

## 6. Key Business Rules

1. Every amount is an integer in paisa.
2. For every expense, the participant shares must sum exactly to the total.
3. The sum of all members' net balances in a trip is always zero.
4. Only an Admin can remove members, change trip status, or manage invite links.
5. A trip has exactly one currency, set at creation.
6. An expense amount must be greater than zero.
7. The payer and every participant of an expense must be members of the same trip.
8. Leftover paisa from a split are given one at a time to participants in ascending member ID order.
9. Settlement is advisory. Marking a suggested payment as paid records it but never moves money.
10. Expenses cannot be added, edited, or deleted once a trip is Settling or Archived (Proposed).

---

## 7. Data Overview (Conceptual)

Main entities: User, Trip, Membership (user, trip, role), ItineraryItem, Expense, ExpenseShare, Poll, PollOption, Vote, PackingItem. The full ERD belongs in the Design Document.

Proposed detail for Epics E4 and E5: an Expense stores description, amount in paisa, payer, creator, split type, and date. An ExpenseShare stores the expense, the participant, and the share in paisa. A SettlementPayment (Could) stores the trip, the paying member, the receiving member, the amount in paisa, who marked it paid, and when.

---

## 8. Open Questions

1. Is voting (E6) in the first release or deferred?
2. How are poll ties resolved (earliest vote, Admin decides, or revote)?
3. Should a Guest be able to view a trip before logging in?
4. Is token authentication stateless (JWT) or session based, given Thymeleaf pages?
5. What happens to a member's expenses if they are removed from a trip?
6. Proposed answer to the question above (Member A): an Admin cannot remove a member whose net balance is not zero. Once the balance is zero the member is removed, and their past expenses and shares are kept for history and shown as "Former member".
7. Can expenses be edited or deleted after a trip moves to Settling? Proposed: no (FR-38), so that suggested payments stay valid.
8. Does marking a payment as paid change the balances shown? Proposed: yes, the remaining balance is shown, but the original expenses are never changed (FR-43).
9. Is the payer included in an equal split automatically? Proposed: only if the payer is also selected as a participant.
10. Which participant receives the extra paisa in an uneven split? Proposed: the lowest member ID first (FR-37).

---

### Change Log

| CR ID | Date | Requested by | Change | Reason | Impact | Decision | Version |
|---|---|---|---|---|---|---|---|
| CR-001 | Dec 2026 | Team | Converted SRS to Markdown | Living doc in repo | None | Accepted | 1.0 |
| CR-002 | Dec 2026 | Team | Added Appendix A: 4+1 Architectural Views and linked diagram sources | Architecture documentation | Docs expansion | Accepted | 1.1 |
---

## 9. Approval

| Name | Role | Version approved | Date |
|---|---|---|---|
| Ream | Team member 1 | Approved | 29/11/26 |
| Rujman | Team member 2 | Approved | 29/11/26 |
| Ayaan | Team member 3 | Approved | 29/11/26 |
| Usaed | Course instructor | Approved | 29/11/26 |

---

## Appendix A: Architectural Views (4+1)

These diagrams describe WanderSync from five viewpoints, following Kruchten's 4+1 model.

| View | Audience | Question it answers | Diagrams |
|---|---|---|---|
| Scenarios (+1) | Everyone | What can users do? | Use case diagram |
| Logical | Developers | What are the main classes and data? | Class diagram, ER diagram |
| Process | Developers | How does it behave at runtime? | Sequence diagrams (create trip, log expense), state diagram (trip lifecycle), activity diagram (settlement) |
| Development | Developers | How is the code organised? | Package diagram |
| Physical | Operations | Where does it run? | Deployment diagram |

### A.1 Scenarios view (+1)
Use case diagram: shows actors (Guest, Member, Admin) and main use cases grouped by feature (accounts, trip setup, voting, itinerary, packing, expenses, lifecycle).
Source: `docs/diagrams/use-case.md`

### A.2 Logical view
Class diagram: shows core entities (`User`, `Trip`, `Membership`, `ItineraryItem`, `PackingItem`, `Poll`, `Expense`, `ExpenseShare`), enums (`Role`, `TripStatus`), and the controller/service/repository chain.
Source: `docs/diagrams/class-diagram.md`

ER diagram: shows database tables and relationships matching the class diagram.
Source: `docs/diagrams/database-schema.md`

### A.3 Process view
Sequence diagram (create trip): `User → Browser → TripController → TripService → TripRepository / MembershipRepository → MySQL`, with validation and admin membership creation.
Source: `docs/diagrams/sequence-create-trip.md`

Sequence diagram (log expense): `ExpenseService` validation, `SplitStrategy.split()`, and saving `Expense` + `ExpenseShare`.
Source: `docs/diagrams/sequence-add-expense.md`

State diagram (trip lifecycle): `Draft → Active → Settling → Archived` transitions and locked states.
Source: `docs/diagrams/trip-lifecycle.md`

Activity diagram (settlement): balance calculation, greedy debtor/creditor matching, at most `n-1` suggested payments.
Source: `docs/diagrams/settlement-flowchart.md`

### A.4 Development view
Package diagram: layered organization (presentation, application, domain, infrastructure) and dependency direction.
Source: `docs/diagrams/package.md`

### A.5 Physical view (Deployment)
Deployment diagram: client, Nginx, application server, Redis, RabbitMQ, PostgreSQL primary/replica nodes with protocols.
Source: `docs/diagrams/deployment.md`

The use case diagram is the +1: it ties the other four views together, because each scenario can be traced through the class, sequence, package, and deployment views.
