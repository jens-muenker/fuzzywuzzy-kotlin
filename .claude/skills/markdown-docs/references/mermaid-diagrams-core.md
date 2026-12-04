# Mermaid Core Diagrams

Core diagram types with minimal examples. Labels in English.

## Flowchart

**When:** Architecture, decision trees, data flow.

```mermaid
accTitle: Booking flow
accDescr: Simplified flow from event selection to confirmation

flowchart TD
    startNode[Select event] --> checkAuth{Signed in?}
    checkAuth -->|yes| book[Book]
    checkAuth -->|no| login[Login]
    login --> book
    book --> doneNode[Confirmation]
```

## Sequence Diagram

**When:** API calls, service interaction, request/response.

```mermaid
accTitle: Login sequence
accDescr: Client, API and auth service during JWT login

sequenceDiagram
    participant Client
    participant API
    participant AuthService
    Client->>API: POST /auth/login
    API->>AuthService: validate(credentials)
    AuthService-->>API: token
    API-->>Client: 200 JWT
```

## Class Diagram

**When:** Domain model, type relationships.

```mermaid
accTitle: Booking domain model
accDescr: Event, Booking and User with associations

classDiagram
    class Event {
        +UUID id
        +String title
        +book()
    }
    class Booking {
        +UUID id
        +confirm()
    }
    class User {
        +UUID id
        +String email
    }
    User "1" --> "*" Booking
    Event "1" --> "*" Booking
```

## State Diagram

**When:** State machines, status transitions.

```mermaid
accTitle: Booking status
accDescr: States of a booking from draft to completed

stateDiagram-v2
    [*] --> Draft
    Draft --> Paid: Payment
    Paid --> Confirmed: Approval
    Confirmed --> [*]
    Draft --> Cancelled: Abort
    Cancelled --> [*]
```

## Entity Relationship Diagram (experimental)

**When:** Database schema, table relationships.

```mermaid
accTitle: Event database schema
accDescr: Tables events, bookings and users with foreign keys

erDiagram
    USER ||--o{ BOOKING : creates
    EVENT ||--o{ BOOKING : has
    USER {
        uuid id PK
        string email
    }
    EVENT {
        uuid id PK
        string title
    }
    BOOKING {
        uuid id PK
        uuid user_id FK
        uuid event_id FK
    }
```

## Gantt

**When:** Schedules, milestones, releases.

```mermaid
accTitle: Release planning
accDescr: Q2 milestones for library and demo app

gantt
    title Release Q2
    dateFormat YYYY-MM-DD
    section Library
    API v2           :a1, 2026-04-01, 30d
    Migration        :a2, after a1, 14d
    section Demo App
    Search UI        :b1, 2026-04-15, 45d
```

## Pie Chart

**When:** Shares, distributions (few segments).

```mermaid
accTitle: Event type distribution
accDescr: Share of event categories in the last quarter

pie title Event categories
    "Dinner" : 45
    "Workshop" : 30
    "Networking" : 25
```

## Reference

Full syntax: [Mermaid Diagram Types](https://mermaid.js.org/intro/#diagram-types)
