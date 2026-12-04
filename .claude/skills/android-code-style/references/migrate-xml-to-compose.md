# XML → Compose Migration (CMP-22)

Source: Google AST `migrate-xml-views-to-jetpack-compose` (Apache-2.0), adapted to MVVM + hybrid XML/Compose.

## When to use

Migrate individual XML layouts to Compose step by step — **UI only**, interop with existing Fragments/ViewModels remains.

## MUST

- Migrate **incrementally**: one layout/candidate per PR, no big bang.
- ViewModel and domain/data remain **unchanged** — only the presentation layer changes.
- Visual parity before removing XML (screenshot baseline or existing screenshot test).
- After migration: remove the XML layout + unused ViewBinding references.

## 10-step workflow

1. **Choose a candidate** — leaves first (list item, widget, simple detail row); no complex Coordinator/custom view monsters as the first one.
2. **Analyze the layout** — hierarchy, custom views, `include`/`merge`, data binding vs. manual binding.
3. **Plan** — document order, interop points (`ComposeView` in Fragment vs. full screen Compose), risks.
4. **Baseline** — screenshot of the XML screen (Espresso/UI Automator or manual).
5. **Dependencies** — Compose BOM, compiler plugin, if needed `compose-ui-tooling-preview` for previews.
6. **Theming** — `MaterialTheme` / app theme at the Compose root; do not carry over loose colors from XML.
7. **Migrate the layout** — declarative Compose; `Modifier` instead of `layout_*`; states from the ViewModel via `collectAsStateWithLifecycle()`.
8. **Validate** — visually against the baseline; check for identical scroll/inset/IME behavior.
9. **Replace usages** — `ComposeView.setContent { }` or screen composable; the Fragment keeps the `_binding = null` lifecycle.
10. **Remove XML** — layout XML, unused styles/drawables only if truly obsolete.

## Hybrid (Fragment + ComposeView)

```kotlin
// Fragment: ViewBinding only for the ComposeView container
binding.composeHost.setContent {
    AppTheme {
        MigratedScreen(
            uiState = viewModel.uiState.collectAsStateWithLifecycle().value,
            onAction = viewModel::onAction,
        )
    }
}
```

- **MUST NOT:** call a repository or use case in the composable.
- **SHOULD:** use the Screen/Content split as in `ui-jetpack-compose.md` (CMP-15).

## Candidate priority

| Priority | Candidate | Reason |
|----------|-----------|--------|
| High | List items, chips, small cards | Little state, high reuse value |
| Medium | Simple detail sections | ViewModel already exists |
| Low | Complex custom views, WebView embeds | High interop effort |

## MUST NOT

- Permanently maintain XML and Compose in parallel for the **same** UI.
- Migrate without theme integration (`Color(0xFF…)` hardcoded).
- `setContent` without lifecycle awareness in Fragment hosts.

## Review checklist

- [ ] One candidate, one PR?
- [ ] ViewModel API unchanged?
- [ ] Baseline screenshot compared?
- [ ] XML + dead binding refs removed?
- [ ] MVVM boundaries respected (no repository in composable)?

## See also

- `references/ui-jetpack-compose.md` (CMP-11.3 migration)
- `ui-xml-view-system.md` (XML-12 interop)
- `material-3` skill (theming)
- AST mirror: `vendor/ast/jetpack-compose/migration/migrate-xml-views-to-jetpack-compose/`
