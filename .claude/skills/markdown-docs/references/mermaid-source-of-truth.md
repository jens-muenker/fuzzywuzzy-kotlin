# Mermaid-First Source of Truth (K-Dense)

Upstream: [K-Dense markdown-mermaid-writing](https://github.com/K-Dense-AI/scientific-agent-skills/tree/main/skills/markdown-mermaid-writing) (Apache-2.0 content via Superior Byte Works; skill under MIT repo). Project rules win in case of conflict.

## Philosophy

Commit structural and relational diagrams as **Mermaid in Markdown** first — not as PNG/Matplotlib/AI image.

| Criterion | Mermaid in `.md` | Image (Python/AI) |
|-----------|------------------|------------------|
| Readable Git diff | yes | no |
| Editable without regenerating | yes | no |
| GitHub/IDE preview | yes | only if hosted |
| Tokens vs. prose description | often fewer | more / vision needed |

## Three-Phase Workflow

1. **Phase 1 (MUST):** Mermaid fence in `.md` = source of truth (`accTitle` / `accDescr` where supported)
2. **Phase 2 (optional):** Data charts (scatter with real values) → Python/matplotlib — see plugin `python`
3. **Phase 3 (optional):** Polished raster images — only if Mermaid cannot convey the message

The Mermaid source stays in the repo even after phase 2/3.

## Relationship to Existing MERM Rules

| Topic | Applies |
|-------|------|
| No `style` / `classDef` in project docs | Project MERM rules — do **not** adopt K-Dense colours |
| No emoji on every H2 | DESLOP / project style — **no** K-Dense emoji H2 |
| Export/validate | `mermaid-workflow.md` |
| Type selection | `mermaid-type-catalog.md` |
