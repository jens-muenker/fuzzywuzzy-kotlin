---
description: Jetpack Compose rules for the demo app (Material 3, state hoisting)
paths:
  - "app/src/**/*.kt"
---

# Jetpack Compose

- Compose and Material 3 only, no XML layouts, no AppCompat.
- **State hoisting:** stateless composables take `modifier: Modifier = Modifier` as the first optional parameter. Events are lambdas.
- Side effects only in `LaunchedEffect`, `DisposableEffect` and related APIs, never in the composable body.
- Long lists: `LazyColumn` with `key`.
- Strings come from `strings.xml` (`stringResource`), no literals in the UI.
- One file and one `@Preview` per larger UI composable. The file name matches the composable name.
- Colors and typography come from `MaterialTheme`, no hard-coded color values. Details in the `material-3` skill.
- Performance: `jetpack-compose-performance` skill.
