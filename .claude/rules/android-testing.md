---
description: Test strategy and coverage requirements
paths:
  - "**/src/test/**/*.kt"
---

# Tests

- JUnit 4, arrange-act-assert, descriptive test names. Use Mockito only when a real instance is not enough.
- The library is tested with local JUnit tests without Robolectric. Robolectric is used only for Compose UI tests in `:app` (`createComposeRule`).
- No instrumented tests: CI has no emulator.
- **Coverage MUST** be at least 80 % (`./gradlew koverVerify`, report under `build/reports/kover/html`). New logic comes with its tests.
- Tests are deterministic: no wall-clock time, no random values, no network access.
