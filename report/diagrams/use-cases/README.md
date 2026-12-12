# RP07 use-case image sources

The manifest defines the twelve approved UC families and actor associations. `render.py` produces four monochrome UML views as PNG (for LaTeX) and SVG (for zoom/editing). Actors are outside one subject boundary; ellipses represent UC families; solid lines are undirected participation associations. Shared approach segments are visual routing, not extra UML relationships or execution flow. A03 is conditional on inference, A04 on email opt-in; UC08b is excluded. No include/extend is added merely to imply chronology.

Outputs are in [the image folder](../../images/use-cases/index.md). The images are already committed; no software is needed to review them. To regenerate, use Python with Pillow and a Unicode TrueType font:

    python report/diagrams/use-cases/render.py --font /path/to/font.ttf

The renderer supports a few common font paths when `--font` is omitted. A different font can change wrapping; inspect all four outputs after regenerating. This script renders documentation only, not product implementation. No TeX compiler is required. RP08 activity/sequence/state/domain work is paused; this directory contains only RP07 use cases.
