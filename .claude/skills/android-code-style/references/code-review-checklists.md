# Code Review Checklist

Master checklist for PR reviews. Detailed checklists:

- **XML View:** [XML-14](ui-xml-view-system.md#xml-14-code-review-checklist-viewxml)
- **Compose:** [CMP-15](ui-jetpack-compose.md#cmp-15-code-review-checklist-compose) and [CMP-18.5](ui-jetpack-compose.md#cmp-185-expressive-design-checklist) in `ui-jetpack-compose.md`
- **MD3 design:** [material-3 SKILL.md](../../material-3/SKILL.md)
- **Documentation:** [DOC-01–DOC-09](../../code-documentation/references/principles.md) in `code-documentation`

---
- [ ] Code follows the naming conventions (`var`/`val` camelCase; `const val` only `UPPER_SNAKE_CASE`)
- [ ] No dependency on ad-hoc scripts (`scripts/`, `tools/` or similar); maintenance via IDE and Gradle/plugins
- [ ] `package` declaration matches the folder structure under `src/.../java`
- [ ] No unneeded imports (Optimize Imports / tooling green)
- [ ] No magic numbers/strings
- [ ] No code duplication
- [ ] Error handling implemented
- [ ] Clean code principles followed

### Architecture
- [ ] MVVM architecture is followed
- [ ] View knows only the ViewModel
- [ ] ViewModel knows only use cases
- [ ] Use cases contain business logic
- [ ] Repository abstracts data sources


### Dependency Injection
- [ ] No DI framework is introduced; dependencies are wired manually
- [ ] Constructor injection preferred
- [ ] Dependency wiring is structured correctly

### UI – XML (View System)
- [ ] Complete checklist [XML-14](ui-xml-view-system.md#xml-14-code-review-checklist-viewxml) worked through
- [ ] ViewBinding (XML-03): `_binding = null` in `onDestroyView`
- [ ] Lifecycle (XML-04): `viewLifecycleOwner` + `repeatOnLifecycle(STARTED)`
- [ ] ViewModel (XML-05): no repository in the Fragment; central `render(state)`
- [ ] RecyclerView (XML-06): DiffUtil/AsyncListDiffer, item binding
- [ ] Layout (XML-02): strings/dimens/constraints; no scrollable LinearLayout lists

### UI – Jetpack Compose (if used)
- [ ] Complete checklist [CMP-15](ui-jetpack-compose.md#cmp-15-code-review-checklist-compose) worked through
- [ ] **Material 3 Expressive:** [CMP-18.5](ui-jetpack-compose.md#cmp-185-expressive-design-checklist) ticked off; reference [material-3 SKILL.md](../../material-3/SKILL.md) checked
- [ ] UDF + ViewModel (CMP-01, CMP-02); `collectAsStateWithLifecycle()`
- [ ] Side effects only via Effect APIs (CMP-04)
- [ ] `Lazy*` with `key` / `key { }` in loops (CMP-05)
- [ ] Layout: Column/Row/Box, modifier chain, scroll vs. lazy ([CMP-20](ui-jetpack-compose.md#cmp-20-layout-basics-compose))
- [ ] Stability: immutable UI models (CMP-07)
- [ ] App theme / MaterialTheme (CMP-08); `MotionScheme.expressive()` active
- [ ] Semantic design tokens: color, typography, shape, 8 dp spacing (CMP-18.2)
- [ ] Official M3 components, no re-implementations (CMP-18.3)
- [ ] Button labels: no fixed height for multi-line text; long CTAs stacked vertically (CMP-08.6–08.8)
- [ ] **1 UI composable = 1 file** (CMP-14.6); file name = composable name
- [ ] Previews for every UI composable file except the thin `*Screen` (light + dark) (CMP-12.1)
- [ ] Structural UI duplicates: [CMP-19](ui-jetpack-compose.md#cmp-19-reusable-compose-ui--structural-duplicates) checked or justified
- [ ] Common UI: slots, one root `Modifier`, theme instead of parameter drilling ([CMP-19.6](ui-jetpack-compose.md#cmp-196-compose-design-patterns-reuse-without-over-engineering))

### Testing
- [ ] Unit tests present
- [ ] Integration tests present
- [ ] UI tests present
- [ ] Tests use the Arrange-Act-Assert pattern
- [ ] Fakes are preferred over mocks
- [ ] Domain/use case logic: PIT mutation score in the green range

### Security
- [ ] Sensitive data is encrypted
- [ ] HTTPS is used
- [ ] Input validation present
- [ ] ProGuard/R8 is enabled

### Performance
- [ ] RecyclerView is optimized (View UI) or lists in Compose with `key` / lean items
- [ ] Database queries are optimized
- [ ] Memory leaks are avoided
- [ ] Images are cached
- [ ] (Compose) Expensive computations with `remember`; unnecessary recompositions monitored with profiler / tests

### Room Database
- [ ] Room is used for the local database
- [ ] KSP is used for code generation (not KAPT)
- [ ] Schema export is enabled
- [ ] Migrations are defined for schema changes
- [ ] Exported schema `app/schemas/.../N.json` committed
- [ ] Manual migration SQL matches `createSql` + index names from the schema
- [ ] `runMigrationsAndValidate(..., true)` present for new migration
- [ ] Indices exist for frequently queried fields
- [ ] Type converters for complex data types

### License and Dependency Page
- [ ] License report plugin is configured
- [ ] JSON is generated automatically and copied into assets
- [ ] License Fragment shows all dependencies
- [ ] Links to project URLs work
- [ ] Navigation to the license page is implemented

---

**Last updated:** May 2026 (detailed UI requirements XML + Compose)
**Version:** 1.2.0

## Details per Topic

| Check item | File |
|------------|------|
| Architecture, domain, date/time | `architecture-and-mvvm.md`, `domain-layer.md` |
| Naming, packages | `code-style-and-naming.md` |
| XML, Compose | `ui-xml-view-system.md`, `ui-jetpack-compose.md` |
| Tests, security, performance | `testing.md`, `security.md`, `performance.md` |
