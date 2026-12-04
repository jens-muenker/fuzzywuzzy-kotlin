# Markdown and Mermaid Review Checklist

Master checklist for `/markdown-reviewer`. Output format as for other reviewers:

```
## Critical (must fix)
- MD-xx / MERM-xx / DESLOP-xx: issue → fix

## Suggestion (should fix)
- …

## Nice to have
- …
```

## Markdown Structure (MD)

- [ ] MD-01: Exactly one H1
- [ ] MD-02: English
- [ ] MD-03: No skipped heading levels
- [ ] MD-04: Blank lines around blocks
- [ ] MD-05: Trailing newline at end of file
- [ ] MD-06–MD-07: Fenced blocks with language
- [ ] MD-08–MD-09: Links formatted correctly
- [ ] MD-10: Images with alt text
- [ ] MD-14–MD-18: ATX, bold/italic, tables, HR

## Mermaid (MERM)

- [ ] MERM-01: ` ```mermaid ` fence
- [ ] MERM-02: Node IDs without spaces
- [ ] MERM-03: Special characters in labels quoted
- [ ] MERM-04: `accTitle` present
- [ ] MERM-05: `accDescr` for complex diagrams
- [ ] No `style` / `classDef` in project docs
- [ ] Diagram type fits the content (see `mermaid-type-catalog.md`)
- [ ] Math only with `$$` in flowchart/sequence (see `mermaid-math.md`)

## Prose Deslop (DESLOP)

- [ ] DESLOP-01–DESLOP-14 per `prose-deslop.md` (the table there is the source)

## Cross-Stack

- [ ] Code examples in `.md` with a meaningful language tag
- [ ] For API docs: reference to OpenAPI/DOC-06 where relevant
- [ ] Internal links relative and resolvable

## Mermaid Auditor (per diagram)

| Status | Meaning |
|--------|---------|
| **Valid** | Syntax and MERM rules satisfied |
| **Warning** | MERM-05 missing, suboptimal diagram choice |
| **Error** | Syntax error, missing accTitle, invalid IDs |

Report format:

```
## Diagram 1 (line 42, flowchart)
Status: Valid | Warning | Error
- MERM-xx: …
```
