# Compose Styles API (MD3-STY)

Source: Google AST `styles` (Apache-2.0), supplements `theming-and-dynamic-color.md`.

## Status

**Experimental** — only for **custom components** and **custom themes**, not for standard Material Design components.

## Prerequisites

| Requirement | Value |
|-------------|------|
| `compileSdk` | ≥ 37 |
| Compose BOM | `2026.04.01+` or `foundation` ≥ `1.12.0-alpha01` |
| Opt-in | `-opt-in=androidx.compose.foundation.style.ExperimentalFoundationStyleApi` |

```kotlin
// build.gradle.kts (module)
kotlin {
    compilerOptions {
        freeCompilerArgs.add("-opt-in=androidx.compose.foundation.style.ExperimentalFoundationStyleApi")
    }
}
```

## When to Use

- A custom design system with reusable **component styles** instead of duplicated `Modifier` chains.
- Migrating layout properties (padding, background, size) to unified `Style` definitions.
- State-based styles (`pressed`, `hovered`, `focused`) via `Modifier.styleable`.

## When **Not** to Use

- Standard M3 buttons, text fields, cards — use `MaterialTheme` + M3 composables there.
- Projects that have not completed their Compose migration.
- Projects still on Material 2 (`androidx.compose.material.MaterialTheme`) — move to MD3 first.

## Core Concepts

1. **`ComponentStyles` object** — central `Style` definitions per custom component.
2. **`Modifier.styleable`** — bind a style to a composable, animate states.
3. **Theme integration** — provide styles via `CompositionLocal` / custom theme.
4. **Styles vs. modifiers** — style for reusable token combinations; modifier for one-off layout adjustments.

## Migration Workflow (short)

1. Analyse the theme structure (`Theme.kt`, `LocalColorScheme`, Typography, Shapes).
2. Create `ComponentStyles.kt` — one `Style` per custom component.
3. Gradually move hardcoded `Modifier.padding/background/size` into styles.
4. State transitions (pressed/hovered) in style definitions instead of inline `clickable` modifiers.

## Project Note

The demo app uses **Material 3** (`MaterialTheme`). Use the Styles API only for **project-specific** custom components (e.g. result cards with their own design token set) — not as a replacement for M3 theming.

## MUST NOT

- Enable the Styles API without opt-in and without compileSdk 37.
- Replace M3 component styles where `MaterialTheme` is sufficient.
- Experimental APIs in merge-blocking MUST rules without justification in the PR.

## See Also

- `references/theming-and-dynamic-color.md`
- `references/color-system.md`, `references/typography-and-shape.md`
