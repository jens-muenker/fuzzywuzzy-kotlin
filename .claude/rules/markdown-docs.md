---
description: Markdown and Mermaid conventions for project documentation
paths:
  - "README.md"
  - "**/AGENTS.md"
  - ".claude/**/*.md"
---

# Markdown documentation

## MUST

- MD-01: Exactly one `#` H1 per file
- MD-02: English
- MD-04: Blank lines around headings, code blocks and lists
- MD-06–MD-07: Fenced blocks with a language identifier
- MERM-01–MERM-04: ` ```mermaid `, IDs without spaces, special characters quoted, `accTitle`
- DESLOP-01–DESLOP-03, DESLOP-07–DESLOP-10: no filler phrases, no repetition, facts unchanged, minimal diff, active and concrete

## SHOULD

- MERM-05: `accDescr` for complex diagrams
- MD-08–MD-09: Formatted links
- DESLOP-06, DESLOP-11–DESLOP-14: sparing bold, no marketing words, rhythm, score

## MUST NOT

- Manual Mermaid colors (`style`, `classDef`)
- Bare URLs outside code blocks
- DESLOP-04, DESLOP-05: empty headings, single-item lists

Details: @.claude/skills/markdown-docs/SKILL.md · Review: `/markdown-reviewer`
