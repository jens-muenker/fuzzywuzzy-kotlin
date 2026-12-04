---
name: markdown-docs
description: >
  Write and review Markdown structure, Mermaid diagrams (accessibility, math) and prose deslop (MD-, MERM-, DESLOP rules).
  English. Use when writing or reviewing .md documentation, AGENTS.md or Mermaid diagrams.
paths:
  - "docs/**/*.md"
  - "**/AGENTS.md"
  - ".claude/**/*.md"
---

# Markdown Documentation

Where this conflicts with generic Markdown advice, **this skill** wins. Code docs in `.md` examples follow [`code-documentation`](../code-documentation/SKILL.md).
Passive rule: `.claude/rules/markdown-docs.md`. Slash: `/markdown-docs [format|mermaid|deslop|review]`.

Levels: **MUST** blocks merge, **SHOULD** requires a justification for deviation, **MUST NOT** is forbidden.

## Workflow

1. Read the target file.
2. Check structure against MD-01–MD-20.
3. Mermaid: choose a type, check MERM syntax, validate first when exporting.
4. Check prose against DESLOP-01–DESLOP-14.
5. Apply fixes, re-read the file, output a report.

## References (read only the matching file)

| File | Read for |
|------|----------|
| `references/markdown-structure.md` | Structure, links, tables (MD-01–MD-20) |
| `references/mermaid-overview.md` | MERM-01–MERM-05, rendering, security |
| `references/mermaid-type-catalog.md` | Choosing a diagram type |
| `references/mermaid-diagrams-core.md` | Flowchart, sequence, class, state, ER, Gantt, pie |
| `references/mermaid-diagrams-extended.md` | Quadrant, XY, C4, Kanban and more |
| `references/mermaid-radar-gotchas.md` | `radar-beta`, XY pitfalls |
| `references/mermaid-source-of-truth.md` | Mermaid-first instead of PNG |
| `references/mermaid-workflow.md` | Validate, export, theme, batch |
| `references/mermaid-accessibility.md` | `accTitle`, `accDescr`, ARIA |
| `references/mermaid-math.md` | KaTeX, `$$` |
| `references/prose-deslop.md` | DESLOP-01–DESLOP-14 |
| `references/sources-and-claims.md` | Sources and evidence (SRC-01–SRC-05) |
| `references/doc-templates.md` | ADR, how-to, status |
| `references/code-review-checklists.md` | Master checklist (used by `/markdown-reviewer`) |

## Gotchas

| Gotcha | Rule |
|--------|------|
| Multiple or missing H1 | MD-01 |
| Code docs via `/markdown-reviewer` | KDoc/JSDoc: `/documentation-reviewer` |
| Spaces in node IDs | MERM-02 |
| Diagram without `accTitle` | MERM-04 (MUST) |
| `style`/`classDef` | Theme is automatic, no manual colours |
| Filler phrases, meta transitions, marketing words | DESLOP-01, -10, -11 |
| Bare URLs | MD-09 |
| Export without validation | `mermaid-workflow.md` |
| `radar` instead of `radar-beta` | `mermaid-radar-gotchas.md` |

## Review Mode

Output: Critical / Suggestion / Nice to have with `MD-xx` / `MERM-xx` / `DESLOP-xx`. Subagent: `/markdown-reviewer`.
