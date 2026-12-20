r"""Export SVG activity panels as vector PDFs for \includegraphics.

Run from any directory with PyMuPDF installed.
"""

import json
from pathlib import Path

import fitz


here = Path(__file__).resolve().parent
images = here.parent.parent / "images" / "rp08"
manifest = json.loads((here / "render-manifest.json").read_text(encoding="utf-8"))

for diagram in manifest["diagrams"]:
    if diagram["kind"] != "activity":
        continue
    for page in diagram["pages"]:
        source = images / (page["file"] + ".svg")
        with fitz.open(source) as svg:
            with fitz.open("pdf", svg.convert_to_pdf()) as pdf:
                assert len(pdf) == 1 and not pdf[0].get_image_info()
                pdf.subset_fonts()
                pdf.save(source.with_suffix(".pdf"), garbage=4, deflate=True)
