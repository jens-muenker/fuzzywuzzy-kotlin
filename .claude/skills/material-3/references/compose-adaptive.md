# Compose Adaptive UI (MD3-ADP)

Source: Google AST `adaptive` (Apache-2.0), supplements `layout-and-responsive.md` and `navigation-patterns.md`.

## Prerequisites

- **Compose** for all affected screens (otherwise first use the [`migrate-xml-views-to-jetpack-compose`](../../migrate-xml-views-to-jetpack-compose/SKILL.md) skill).

## MUST

- Adaptive layouts via **window size classes** / Material3 adaptive scaffolds — no fixed `width(600.dp)` breakpoints as the only strategy.
- Navigation adapts to the form factor: bottom bar (phone portrait) → navigation rail (tablet/foldable unfolded).
- Multi-pane only when the content justifies it (master-detail, not an empty second column).

## Workflow (subset depending on task)

1. **Verify UI** — `@Preview` for phone, foldable, tablet, desktop (`FormFactorPreviews` pattern); screenshot tests where sensible.
2. **Adaptive navigation** — `NavigationSuiteScaffold` / adaptive nav bar↔rail; rail at the screen edge on large handhelds.
3. **Multi-Pane** — `ListDetailPaneScaffold`, `SupportingPaneScaffold`; Nav 3 scenes for a back stack per pane.
4. **List columns** — Grid/FlexBox or `LazyVerticalGrid` instead of a narrow phone list on tablets.
5. **App bar on scroll** — `exitUntilCollapsed` / scroll behaviour for more content area.

## Form Factor Previews

```kotlin
@Preview(name = "Phone", device = Devices.PHONE, showBackground = true)
@Preview(name = "Foldable", device = Devices.FOLDABLE, showBackground = true)
@Preview(name = "Tablet", device = Devices.TABLET, showBackground = true)
@Preview(name = "Desktop", device = Devices.DESKTOP, showBackground = true)
annotation class FormFactorPreviews
```

## MediaQuery / Grid / FlexBox

- **MediaQuery API** for pointer (mouse) and text input (keyboard) — do not assume touch only.
- **Grid/FlexBox** for a responsive column count instead of manual `when (windowSizeClass)`.
- **Nav 3 scenes** for pane-specific back stacks in master-detail.

## Project Relevance

| Form factor | Typical adaptation |
|------------|-------------------|
| Phone | Bottom nav, single pane |
| Tablet / Foldable | Nav rail, list-detail for result lists |
| Desktop (rare) | Rail + wider content columns |

Wear/XR: use platform-specific guidance.

## MUST NOT

- Scale the phone layout 1:1 onto watch/XR.
- Adaptive navigation without inset/safe area handling.
- Two parallel navigation systems (Nav 2 host + Nav 3 display) on the same screen.

## See Also

- `references/layout-and-responsive.md`
- `references/navigation-patterns.md`
