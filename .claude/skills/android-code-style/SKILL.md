---
name: android-code-style
description: >
  Android/Kotlin conventions for fuzzywuzzy-kotlin (MVVM, Room, XML-01–15, Compose CMP-00–20, tests, security).
  Use when writing or reviewing Android code, ViewModels, Compose screens or Room migrations.
  For MD3 tokens/components also load material-3.
paths:
  - "app/src/**/*.kt"
  - "app/src/**/*.xml"
  - "fuzzywuzzy_kotlin/src/**/*.kt"
  - "**/build.gradle.kts"
---

# Android Code Style (fuzzywuzzy-kotlin)

Package `com.github.jensmuenker.fuzzywuzzy`. Modules: `:app` (Compose demo app) and `:fuzzywuzzy_kotlin` (string matching library); no DI framework. Where this conflicts with generic Android knowledge, **this skill** applies.
Passive rules: `.claude/rules/android-*.md`. Slash: `/android-code-style [review|compose|xml|architecture|data|test]`.

Levels: **MUST** blocks the merge, **SHOULD** requires justifying a deviation in the PR, **MUST NOT** is forbidden.

## Where to Go for Which Topic

Paths relative to `references/`; read only the matching file.

| Topic | File |
|-------|------|
| MVVM, layers, project structure, date/time (AND-DT) | `architecture-and-mvvm.md` |
| Naming, packages, comments | `code-style-and-naming.md` |
| KDoc (DOC-01–DOC-09) | [`code-documentation`](../code-documentation/SKILL.md) |
| XML/ViewBinding (XML-01–15) | `ui-xml-view-system.md` |
| Compose (CMP-00–20) | `ui-jetpack-compose.md` (only for Compose work) |
| MD3 tokens, components, audit | [`material-3`](../material-3/SKILL.md) |
| Use cases, Result | `domain-layer.md` |
| Tests (fakes, AAA, test runner, PIT) | `testing.md` |
| Security, intents, ProGuard | `security.md` |
| Performance | `performance.md` |
| Edge-to-edge/insets (only for insets work) | `edge-to-edge.md` |
| XML → Compose (only for migration) | `migrate-xml-to-compose.md` |
| PR review | `code-review-checklists.md` (refers to the topic files) |

## Layer Rules

| From | May know | Not |
|------|----------|-----|
| View (Fragment/`@Composable`) | ViewModel | Repository, use case, DAO, Retrofit |
| ViewModel | Use cases | Repository directly |
| Use case | Repository interfaces (domain) | Implementations |
| Repository impl | Data sources, mappers | Passing DTOs upwards |

## Gotchas

| Gotcha | Rule |
|--------|------|
| Repository in Fragment/Composable | XML-05, CMP-01.2 |
| `_binding` not cleared | `_binding = null` in `onDestroyView()` (XML-03) |
| Wrong lifecycle scope | `viewLifecycleOwner` + `repeatOnLifecycle(STARTED)` (XML-04) |
| `collectAsState()` | `collectAsStateWithLifecycle()` (CMP-00.4) |
| Side effects in the composable body | `LaunchedEffect`/`DisposableEffect` (CMP-04) |
| Large list in `Column` | `LazyColumn` with `key` (CMP-05) |
| Room with KAPT / without migration | KSP, schema export, explicit migrations |
| Hardcoded colors, custom buttons instead of M3 | `MaterialTheme.colorScheme`, M3 components (CMP-08, CMP-18) |
| Mocks instead of fakes | Prefer fakes |
| HTTP, tokens in the log | HTTPS only, no secrets in the log |
| Missing KDoc | DOC-01–DOC-04, including tests |
| `androidx.compose.material` (M2), fixed button height, `width(360.dp)` roots | forbidden |

## Compose Screen Pattern (MUST)

```kotlin
@Composable
fun RecipeListScreen(viewModel: RecipeListViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RecipeListContent(state = uiState, onRecipeClick = viewModel::onRecipeClicked)
}

@Composable
fun RecipeListContent(state: RecipeListUiState, onRecipeClick: (Long) -> Unit) { … }
```

Compose PR: tick off CMP-15 + CMP-18.5, load [`material-3`](../material-3/SKILL.md).

## Review Mode

Output: Critical / Suggestion / Nice to have with rule ID. Checklist: `references/code-review-checklists.md` (XML-14 and CMP-15 linked).
