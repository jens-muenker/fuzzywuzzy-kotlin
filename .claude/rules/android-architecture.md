---
description: Architecture of the Compose demo and separation of logic and UI
paths:
  - "app/src/**/*.kt"
---

# Architecture

- UI state flows down, events flow up (UDF). Hoist state only as far as needed for sharing it.
- Calculations live in plain Kotlin functions or classes without Android dependencies (example: `compare` in `CompareResult.kt`) so they can be tested without Robolectric.
- Use `rememberSaveable` when state must survive configuration changes. Add a `ViewModel` only once state no longer fits into the UI.
- No DI framework: pass dependencies as parameters.
