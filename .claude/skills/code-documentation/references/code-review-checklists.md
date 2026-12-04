# Documentation Review Checklist (Kotlin / KDoc)

Supplements the review checklist in `principles.md` with DOC-04 for Kotlin.

## MUST (merge blocker)

- [ ] DOC-01: KDoc on all symbols (public + private), including tests
- [ ] DOC-02: English
- [ ] DOC-03: Why
- [ ] DOC-04: `@param`, `@return` (non-`Unit`), `@throws`, `@property` complete
- [ ] DOC-08: No commented-out code

## DOC-09 Exception

- [ ] Generated code in `**/build/generated/`, `app/schemas/` — no manual documentation required

## Details

See `references/kdoc-comments.md` and `references/principles.md`.
