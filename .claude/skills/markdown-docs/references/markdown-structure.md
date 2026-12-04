# Markdown Structure (MD-01–MD-20)

Applies to documentation in `.md` files. Code examples in Markdown follow the **skill `code-documentation`** (Kotlin → KDoc, TypeScript → JSDoc).

## Binding Rules

| ID | Level | Rule |
|----|-------|------|
| MD-01 | **MUST** | Exactly one `#` H1 at the start of the file |
| MD-02 | **MUST** | Prose and headings in **English** |
| MD-03 | **MUST** | Headings increase by at most one level (`##` → `###`, not `##` → `####`) |
| MD-04 | **MUST** | Blank line before and after every heading, code block, list and blockquote |
| MD-05 | **MUST** | File ends with exactly one trailing newline |
| MD-06 | **MUST** | Fenced code blocks with triple backticks (no tildes, no indented blocks) |
| MD-07 | **MUST** | Language identifier on every fenced block (` ```kotlin `, ` ```mermaid `, ` ```bash `, …) |
| MD-08 | **MUST** | Links with non-empty display text: `[Text](url)` — not `[](url)` |
| MD-09 | **MUST NOT** | Bare URLs outside code blocks — wrap in `[Text](url)` or `` `<url>` `` |
| MD-10 | **MUST** | Images with alt text: `![Description](path)` |
| MD-11 | **SHOULD** | Consistent list marker per list (`-`, not mixed with `*` or `+`) |
| MD-12 | **SHOULD** | Uniform indentation for nested lists (2 or 4 spaces, consistently) |
| MD-13 | **SHOULD** | Lines under 120 characters where practical (running text, not tables) |
| MD-14 | **MUST** | ATX headings (`# Title`), no underline-style headings |
| MD-15 | **MUST** | Bold with `**text**`, italic with `*text*` |
| MD-16 | **MUST NOT** | Trailing whitespace at end of line |
| MD-17 | **MUST** | Tables: header row + separator with `---` per column |
| MD-18 | **MUST** | Horizontal rules only as `---` on their own line, with blank lines above and below |
| MD-19 | **SHOULD** | Reference links: definition must match the reference |
| MD-20 | **SHOULD** | Tight lists: either no blank lines between items or consistently separated — not mixed |

## Structure

```markdown
# Document Title

Short introduction in one paragraph.

## First Section

Text with a blank line before and after.

### Subsection

- List item one
- List item two
```

## Code Blocks

````markdown
```kotlin
fun example(): Unit = Unit
```
````

Inline code: `` `ViewModel` `` for short references.

## Links and Images

```markdown
See [Mermaid overview](./mermaid-overview.md).
API base: <https://api.example.com>
![Architecture overview](./images/architecture.png)
```

## Tables

```markdown
| Column A | Column B |
|----------|----------|
| Value 1  | Value 2  |
```

## English Typography

- Quotation marks in prose: "double quotes"
- Gender-neutral wording where sensible (e.g. "developers", singular "they" — keep it consistent across the project)
- Technical terms (API, ViewModel, REST) unchanged

## Scope

| Context | Skill |
|---------|-------|
| Markdown prose, structure | `markdown-docs` (this document) |
| KDoc in code blocks | Skill `code-documentation` (KDoc, JSDoc) |
| Mermaid diagrams | `mermaid-overview.md`, `mermaid-diagrams-*.md` |
