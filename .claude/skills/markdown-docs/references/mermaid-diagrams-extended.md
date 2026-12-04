# Mermaid Extended Diagrams

Extended diagram types from the [official Mermaid docs](https://mermaid.js.org/intro/). One minimal runnable example per type.

## Quadrant Chart

**When:** Prioritisation, impact/effort matrix.

```mermaid
accTitle: Feature prioritisation
accDescr: Impact vs. effort for backlog items

quadrantChart
    title Feature matrix
    x-axis Low effort --> High effort
    y-axis Low impact --> High impact
    quadrant-1 Implement quickly
    quadrant-2 Strategic
    quadrant-3 Review
    quadrant-4 Avoid
    Push notification: [0.3, 0.8]
    Dark Mode: [0.7, 0.4]
```

## XY Chart

**When:** Time series, numeric comparisons.

```mermaid
accTitle: Bookings per month
accDescr: Monthly booking numbers as an XY chart

xychart-beta
    title "Bookings 2026"
    x-axis [Jan, Feb, Mar, Apr, May]
    y-axis "Count" 0 --> 500
    bar [120, 180, 240, 310, 290]
```

## Requirement Diagram

**When:** Requirements, risks, verification.

```mermaid
accTitle: Auth requirements
accDescr: Security requirements with risk and test

requirementDiagram
    requirement authReq {
        id: 1
        text: JWT-based authentication
        risk: high
        verifymethod: integration test
    }
    element api {
        type: service
    }
    authReq - satisfies -> api
```

## GitGraph

**When:** Branch strategy, merge flow.

```mermaid
accTitle: Git branching
accDescr: Feature branch is merged into main

gitGraph
    commit
    branch feature/login
    checkout feature/login
    commit id: "Login UI"
    checkout main
    merge feature/login
    commit id: "Release 1.2"
```

## C4 Diagram

**When:** Software architecture (context, container).

```mermaid
accTitle: System context
accDescr: User, app and external services

C4Context
    title System context
    Person(user, "User", "Books events")
    System(app, "App", "Mobile/Web")
    System_Ext(payment, "Payment provider", "Payments")
    Rel(user, app, "uses")
    Rel(app, payment, "payments")
```

## Mindmap

**When:** Idea structure, feature breakdown.

```mermaid
accTitle: Onboarding topics
accDescr: Breakdown of the onboarding content

mindmap
  root((Onboarding))
    Profile
      Photo
      Preferences
    Questionnaire
      Personality
      Interests
    Events
      Recommendations
```

## Timeline

**When:** Chronological milestones.

```mermaid
accTitle: Product timeline
accDescr: Important releases and milestones

timeline
    title Product milestones
    2024 : MVP Launch
    2025 : Mobile App
         : Admin Portal
    2026 : Payment integration
```

## ZenUML (sequence alternative)

**When:** Compact sequence diagrams.

```mermaid
accTitle: ZenUML booking
accDescr: Short notation for a booking API call

zenuml
    title Create booking
    Client->API: POST /bookings
    API->DB: insert(booking)
    DB-->API: id
    API-->Client: 201 Created
```

## Sankey

**When:** Flow quantities, conversion funnels.

```mermaid
accTitle: User funnel
accDescr: Flow from registration to active booking

sankey-beta
    Registration,Profile,50
    Registration,Drop-off,30
    Profile,Booking,35
    Profile,Inactive,15
```

## Block Diagram

**When:** Block architecture, components.

```mermaid
accTitle: Application blocks
accDescr: Layers of an application

block-beta
    columns 3
    frontend["UI"]:2
    api["Public API"]
    service["Services"]
    db[("Database")]
    frontend --> api
    api --> service
    service --> db
```

## Packet Diagram

**When:** Network packets, protocol layers.

```mermaid
accTitle: HTTP request packet
accDescr: Simplified packet structure of an API request

packet-beta
    0-15: "Header"
    16-31: "Auth Token"
    32-63: "JSON Body"
```

## Kanban

**When:** Task boards, workflow columns.

```mermaid
accTitle: Sprint board
accDescr: Kanban columns for the current sprint

kanban
    Todo
        [Auth Refactor]
    In Progress
        [Payment Webhook]
    Done
        [Login Screen]
```

## Architecture Diagram

**When:** High-level architecture with icons/groups.

```mermaid
accTitle: Deployment architecture
accDescr: Client, API and database in production

architecture-beta
    group api(cloud)[API Tier]
        service rest[REST API] in api
    group data(cloud)[Data Tier]
        service db[(Database)] in data
    service client[Client App]
    client:R --> L:rest
    rest:R --> L:db
```

## Radar Chart

**When:** Multi-dimensional rating.

```mermaid
accTitle: Stack assessment
accDescr: Radar of module maturity

radar-beta
    title Module maturity
    axis Library, DemoApp, API, Tests, Docs
    curve A[80, 75, 70, 85, 60]
```

## Event Modeling (experimental)

**When:** Event sourcing, domain events.

```mermaid
accTitle: Booking events
accDescr: Domain events in the booking context

eventModeling
    title Booking events
    event BookingCreated
    event PaymentReceived
    event BookingConfirmed
    BookingCreated --> PaymentReceived
    PaymentReceived --> BookingConfirmed
```

## Treemap

**When:** Hierarchical size comparisons.

```mermaid
accTitle: Codebase shares
accDescr: Relative size of the main modules

treemap-beta
    "Project"
        "Library": 40
        "Demo App": 35
        "Tests": 25
```

## Venn Diagram

**When:** Intersections, overlaps.

```mermaid
accTitle: User intersections
accDescr: Overlap of app and web users

venn
    title User platforms
    A "App users"
    B "Web users"
    AB "Both platforms"
```

## Ishikawa (Fishbone)

**When:** Cause analysis, root cause.

```mermaid
accTitle: Login failure analysis
accDescr: Ishikawa for failed logins

ishikawa
    title Login failure
    category Technology
        item Token expired
        item API timeout
    category User
        item Wrong password
```

## Wardley Map

**When:** Strategic landscape, evolution.

```mermaid
accTitle: Auth component map
accDescr: Wardley map of authentication building blocks

wardley
    title Auth landscape
    anchor User[0.1, 0.9]
    component JWT[0.4, 0.6]
    component OAuth[0.6, 0.4]
    User --> JWT
    JWT --> OAuth
```

## TreeView

**When:** Hierarchical trees, file structures.

```mermaid
accTitle: Feature package structure
accDescr: Feature folders as a tree

treeview
    title Features
    root((src))
        booking
            controller
            service
        auth
            controller
            security
```

## Notes

- Some types are **experimental** (`erDiagram`, `eventModeling`) — add a note in docs
- For rendering problems: test with the [Mermaid Live Editor](https://mermaid.live/)
- Syntax updates: [Changelog](https://github.com/mermaid-js/mermaid/releases)
