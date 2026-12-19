# RP08 analysis diagram sources

The semantic source is `manifest.json` for 35 logical views. Activities follow the project [named-swimlane standard](../../../docs/governance/activity-diagram-standard.md); D30 changes RP08 to review of the complete compiled report. No local TeX compilation is performed.

```powershell
npm.cmd ci --ignore-scripts --no-audit --no-fund
npm.cmd run sync
npm.cmd run render
npm.cmd run check
npm.cmd run bundle
```

Pinned local documentation dependencies: @viz-js/viz 3.32.0 and @resvg/resvg-js 2.6.2, in package/lockfile. `sync.mjs` derives aggregate references and the 108 step-to-element paths from deliberately authored refs; it does not invent behavior or ACs. `activity.mjs` draws full-titled vertical lanes with exact responsibility, full Vietnamese names and obstacle-aware orthogonal paths. It emits both continuous activity overviews and report panels. `layout/adnn.json` records boxes, routes, cuts and matching Cxx continuation references. Non-activity state/domain views use generated `dot/`; sequence views use explicit interaction fragments in `render.mjs`.

The report uses `adnn-activity-p01.png`, `p02`, ... for readable activity panels; the base `adnn-activity.svg/.png` remains the uninterrupted overview. Every panel preserves complete nodes/guards and repeats lane headings; Cxx is only an edge continuation, not a UML action/state. Branch-local bullseyes alias existing semantic activity finals. The renderer never silently removes a branch for layout.

PNG outputs are white-background monochrome at 2400px width. SVG remains editable and zoomable. `RP08_FONT` may select a Unicode font; Windows uses Arial. Keep fonts/versions fixed for reproducible pixels. Graphviz state/domain layout uses accentless font metrics restored to exact Unicode in SVG before rasterization; activity/sequence text is generated directly in Unicode.

Review source and final image geometry after edits. Source checks cover references, endpoints, guards, reachability, lane assignment, panel continuity, report assets/citations and unchanged approved ACs. They do not establish human approval, PDF layout, implementation, model accuracy or runtime compliance. Upload the report's actual referenced PNGs; no Node/package files are needed to compile in Prism.

`prepare-prism.mjs` copies only main.tex and its referenced images to `exports/prism-report/`, with a SHA-256 source manifest. It does not compile or create a zip; zip that folder's contents for upload. Refresh the copy after any report or image change.
