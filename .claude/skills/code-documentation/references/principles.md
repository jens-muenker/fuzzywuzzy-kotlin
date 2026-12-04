# Documentation Principles (DOC-01–DOC-09)

Language-neutral rules for code documentation (Kotlin). Syntax: `kdoc-comments.md`.

## Binding Rules

| ID | Level | Rule |
|----|-------|------|
| DOC-01 | **MUST** | Every symbol (public **and** private, including in tests) has a doc block |
| DOC-02 | **MUST** | Doc text and inline comments in **English** |
| DOC-03 | **MUST** | Focus on **why** — business context, constraints, side effects |
| DOC-04 | **MUST** | KDoc tags complete (`@param`, `@return`, `@throws`, `@property`), see `kdoc-comments.md` |
| DOC-08 | **MUST NOT** | Commented-out code instead of deletion |
| DOC-09 | **Exception** | Generated code — no manual documentation required |

## WHY Instead of WHAT (DOC-03)

Good: explains a constraint or business reason.

Bad: repeats the symbol name or the obvious flow without added value.

## TODO / FIXME

With a ticket or issue reference where possible.

## Inline Comments

- Explain magic numbers
- Workarounds with reason and removal condition
- Briefly put complex expressions into context

## Tests

Test classes, test methods and private test helpers **MUST** also be documented (DOC-01). Arrange-Act-Assert sections **SHOULD** be marked with comments.

## Review Checklist

| Check | Rule |
|-------|------|
| Doc block on all changed symbols, including private ones and tests | DOC-01 |
| English, why instead of what | DOC-02, DOC-03 |
| Tags complete | DOC-04 (Kotlin), DOC-05 (TypeScript) |
| OpenAPI on every endpoint, unique `operationId` | DOC-06, DOC-07 |
| No commented-out code | DOC-08 |
| Generated code (`**/build/generated/`, `app/schemas/`, generated API clients) exempt | DOC-09 |
