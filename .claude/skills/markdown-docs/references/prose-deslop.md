# Prose Deslop (DESLOP-01–DESLOP-14)

Removes AI-generated and redundant running text from **Markdown prose**. Does **not** apply to code docs — use the skill `code-documentation` for those.

Sources (one reference, no parallel skill): deslop templates, [stop-slop](https://github.com/hardikpandya/stop-slop), [Vercel writing-guidelines](https://github.com/vercel-labs/writing-guidelines). Hallmark only for unique value — not as a second rule set.

## Binding Rules

| ID | Level | Rule |
|----|-------|------|
| DESLOP-01 | **MUST** | No filler phrases ("It is important to note…", "In summary…", "In this section…") |
| DESLOP-02 | **MUST** | No duplicate explanations of the same matter |
| DESLOP-03 | **MUST** | Do not explain the obvious — only non-trivial logic and constraints |
| DESLOP-04 | **MUST NOT** | Empty headings without content below |
| DESLOP-05 | **MUST NOT** | Lists with only one item (except deliberate checklists) |
| DESLOP-06 | **SHOULD** | Reduce excessive bold/italic — bold only for UI/critical facts |
| DESLOP-07 | **MUST** | Leave content and facts unchanged — only style and redundancy |
| DESLOP-08 | **MUST** | Minimal diff — no broad rewrites without cause |
| DESLOP-09 | **MUST** | Active, concrete: the subject acts; no "by monkeys" passive constructions |
| DESLOP-10 | **MUST** | No formulaic contrasts ("not X, but Y"), no meta transitions ("Now that we have…") |
| DESLOP-11 | **SHOULD** | No marketing words: easy/simple/quick, very/just/really; replace weasel words (`often`, `typically`) with a concrete statement |
| DESLOP-12 | **SHOULD** | Vary rhythm; no three sentences of equal length in a row; no em-dash orgy |
| DESLOP-13 | **SHOULD** | Open a section with a one-sentence summary; headings carry content (not just "Notes") |
| DESLOP-14 | **SHOULD** | Roughly check the deslop score (directness, rhythm, trust, authenticity, density) — rework below ~35/50 |

## Removing Typical Patterns

### Filler Phrases (remove or shorten)

| Bad | Better |
|-----|--------|
| It is important to note that the API uses HTTPS. | The API uses HTTPS. |
| In summary, it can be said that MVVM separates the layers. | MVVM separates View, ViewModel and Domain. |
| In this section we will describe the architecture. | *(the heading is enough — delete the paragraph)* |
| It should be mentioned that … | *(state it directly)* |
| Basically, it holds that … | *(state it directly)* |

### Redundancy

```markdown
<!-- Bad: the same thing twice -->
## Authentication
Login is done via JWT.

### Login
Users sign in via JWT.

<!-- Better: once, precise -->
## Authentication
Users sign in via JWT. Refresh tokens rotate every 24 hours.
```

### Over-Explanation

```markdown
<!-- Bad -->
Git is a version control system that lets developers store code.

<!-- Better: project-specific only -->
Branches follow `feature/`, `fix/`, `release/` — see CONTRIBUTING.
```

## Guardrails (as in deslop)

- Leave behaviour and technical statements **unchanged**
- Do not invent new facts
- Do not restructure sections without being asked — only clean up
- Summary after the deslop pass: 1–3 sentences on what changed

## stop-slop Quick Checks

- Adverbs / passive voice / inanimate subjects with human verbs → rewrite
- Throat-clearing (`Here is…`, `What this means…`) → delete
- Vague declaratives (`The reasons are structural`) → concrete statement
- Pull-quote sentences → normalise

## Vercel Voice (Docs)

- Address the reader directly where sensible; imperative in how-tos
- Keep sentences under ~20 words where possible
- No rhetorical questions; no `easy`/`simple`/`quick` for reader actions
- Lists with a lead-in and colon; code blocks with a language tag

Full upstream rules if needed: `https://raw.githubusercontent.com/vercel-labs/writing-guidelines/main/command.md` (merge only unique value, do not fork 1:1).

## Workflow

1. Read the diff or target file
2. Check paragraphs against DESLOP-01–DESLOP-14
3. Shorten/rephrase minimally (DESLOP-07, DESLOP-08)
4. Keep the MD structure rules from `markdown-structure.md`

## Scope

| Context | Rule set |
|---------|----------|
| Markdown running text | DESLOP-01–DESLOP-14 |
| Code comments (KDoc/JSDoc) | `doc-principles` / platform plugin |
| Mermaid labels | Short, factual — no prose clichés |
