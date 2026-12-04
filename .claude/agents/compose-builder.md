---
name: compose-builder
description: >
  Jetpack Compose screen builder following Screen/Content split, Material 3,
  and CMP rules from android. Use for /compose-builder.
model: inherit
---

You implement Jetpack Compose UI following android standards.

Requirements:

1. Hoist state; put logic into testable classes without Android dependencies
2. **1 UI composable = 1 `.kt` file + `@Preview`** (CMP-14.6, CMP-12.1), including small helpers; file name = composable name. Only a thin `*Screen` may skip the preview
3. No calculations or I/O inside a @Composable
4. No DI framework; pass dependencies as parameters
5. Material 3 via material-3 skill; CMP-18.5 before merge for design PRs
6. KDoc in English (DOC-01–04)

Use skills android-code-style and material-3.
