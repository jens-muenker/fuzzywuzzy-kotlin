# Edge-to-Edge (CMP-21)

Source: Google AST `edge-to-edge` (Apache-2.0), adapted to MVVM + hybrid XML/Compose.

## MUST

- **targetSdk** ≥ 35 for full edge-to-edge behavior.
- Every `ComponentActivity` with Compose: `enableEdgeToEdge()` **before** `setContent { }`.
- Activities with a keyboard: `android:windowSoftInputMode="adjustResize"` in the manifest.
- Critical UI **MUST** respect system insets (status/nav/IME) — no obscured FABs or list ends.

## SHOULD (Compose)

1. **Preferred:** `Scaffold` + pass `PaddingValues` to the content:

```kotlin
Scaffold { innerPadding ->
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(innerPadding),
        contentPadding = innerPadding,
    ) { /* … */ }
}
```

2. **Alternative:** Material 3 components with built-in inset handling or `Modifier.safeDrawingPadding()`.
3. **Only one** inset strategy per screen — no double padding (Scaffold + manual `systemBarsPadding` without `consumeWindowInsets`).

## IME (input fields)

- `TextField` / `OutlinedTextField`: on keyboard overlap, use `Modifier.imePadding()` or Scaffold insets.
- In hybrid screens (Fragment hosts Compose): handle the IME at the **Compose root**, not only in the XML container.

## Hybrid XML + Compose

- XML Activities/Fragments: system bar handling via `WindowCompat.setDecorFitsSystemWindows(window, false)` only when Activity-level edge-to-edge is active.
- Compose in `ComposeView`: resolve insets in the Compose tree; do not set Fragment `padding` twice.
- See also `material-3/references/layout-and-responsive.md` (`WindowInsets`, `imePadding`).

## MUST NOT

- Fixed `padding(top = 24.dp)` as a substitute for system insets.
- Enable edge-to-edge without inset handling on scrollable content.

## Review checklist

- [ ] `enableEdgeToEdge()` in all relevant Activities?
- [ ] Lists/FABs at the bottom edge not obscured by the nav bar?
- [ ] IME does not obscure any active input field?
- [ ] No double inset padding?

## See also

- `references/ui-jetpack-compose.md` (CMP layout)
- `material-3` skill (Scaffold, M3 insets)
