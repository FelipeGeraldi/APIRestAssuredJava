import sys
import textwrap
from pathlib import Path


def _pdf_escape_bytes(data: bytes) -> bytes:
    out = bytearray()
    for b in data:
        if b in (0x28, 0x29, 0x5C):  # ( ) \
            out.append(0x5C)
        if b in (0x0A, 0x0D):  # newlines shouldn't be inside Tj
            out.append(0x20)
        else:
            out.append(b)
    return bytes(out)


def _to_winansi_bytes(s: str) -> bytes:
    # Helvetica in PDF uses WinAnsi encoding; fallback unsupported chars to '?'
    return s.encode("cp1252", errors="replace")


def _wrap_lines(lines: list[str], width: int) -> list[str]:
    wrapped: list[str] = []
    for line in lines:
        if not line.strip():
            wrapped.append("")
            continue
        parts = textwrap.wrap(
            line,
            width=width,
            replace_whitespace=False,
            drop_whitespace=False,
            break_long_words=True,
            break_on_hyphens=False,
        )
        wrapped.extend(parts if parts else [""])
    return wrapped


def build_pdf_from_text(lines: list[str]) -> bytes:
    # US Letter (612x792). Works well in Windows viewers.
    page_w, page_h = 612, 792
    margin_x, margin_top, margin_bottom = 54, 54, 54
    font_size = 11
    leading = 14
    start_y = page_h - margin_top
    max_lines_per_page = int((page_h - margin_top - margin_bottom) / leading)

    pages: list[list[str]] = []
    for i in range(0, len(lines), max_lines_per_page):
        pages.append(lines[i : i + max_lines_per_page])

    objects: list[bytes] = []

    def add_obj(payload: bytes) -> int:
        objects.append(payload)
        return len(objects)

    # 1) Catalog, 2) Pages, 3.. pages, last: Font at the end for easy referencing
    catalog_obj = add_obj(b"<< /Type /Catalog /Pages 2 0 R >>")
    assert catalog_obj == 1

    # placeholder for /Pages, we will fill later
    pages_obj_index = add_obj(b"")
    assert pages_obj_index == 2

    page_obj_ids: list[int] = []
    content_obj_ids: list[int] = []

    # Font object id (will be created now so we can reference it)
    font_obj_id = add_obj(b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>")

    # Create content + page objects
    for page_lines in pages:
        content = bytearray()
        content.extend(b"BT\n")
        content.extend(b"/F1 %d Tf\n" % font_size)
        content.extend(b"%d %d Td\n" % (margin_x, start_y))
        content.extend(b"%d TL\n" % leading)

        for line in page_lines:
            if line == "":
                content.extend(b"T*\n")
                continue
            txt_bytes = _pdf_escape_bytes(_to_winansi_bytes(line.rstrip("\n")))
            content.extend(b"(" + txt_bytes + b") Tj\nT*\n")

        content.extend(b"ET\n")

        content_stream = (
            b"<< /Length " + str(len(content)).encode("ascii") + b" >>\nstream\n" + bytes(content) + b"endstream"
        )
        content_id = add_obj(content_stream)
        content_obj_ids.append(content_id)

        page_dict = (
            b"<< /Type /Page /Parent 2 0 R "
            + b"/MediaBox [0 0 %d %d] " % (page_w, page_h)
            + b"/Resources << /Font << /F1 %d 0 R >> >> " % font_obj_id
            + b"/Contents %d 0 R >>" % content_id
        )
        page_id = add_obj(page_dict)
        page_obj_ids.append(page_id)

    kids = b" ".join([f"{pid} 0 R".encode("ascii") for pid in page_obj_ids])
    pages_payload = b"<< /Type /Pages /Kids [ " + kids + b" ] /Count " + str(len(page_obj_ids)).encode("ascii") + b" >>"
    objects[1] = pages_payload  # index 2 in PDF terms (0-based list index 1)

    # Build final PDF
    out = bytearray()
    out.extend(b"%PDF-1.4\n%\xe2\xe3\xcf\xd3\n")

    offsets: list[int] = [0]  # xref 0 entry
    for i, obj in enumerate(objects, start=1):
        offsets.append(len(out))
        out.extend(f"{i} 0 obj\n".encode("ascii"))
        out.extend(obj)
        out.extend(b"\nendobj\n")

    xref_start = len(out)
    out.extend(b"xref\n")
    out.extend(f"0 {len(offsets)}\n".encode("ascii"))
    out.extend(b"0000000000 65535 f \n")
    for off in offsets[1:]:
        out.extend(f"{off:010d} 00000 n \n".encode("ascii"))

    out.extend(b"trailer\n")
    out.extend(b"<< ")
    out.extend(b"/Size " + str(len(offsets)).encode("ascii") + b" ")
    out.extend(b"/Root 1 0 R ")
    out.extend(b">>\n")
    out.extend(b"startxref\n")
    out.extend(str(xref_start).encode("ascii") + b"\n")
    out.extend(b"%%EOF\n")
    return bytes(out)


def main() -> int:
    base = Path(__file__).resolve().parent.parent
    readme_md = base / "README.md"
    out_pdf = base / "README.pdf"

    if len(sys.argv) >= 2:
        readme_md = Path(sys.argv[1]).resolve()
    if len(sys.argv) >= 3:
        out_pdf = Path(sys.argv[2]).resolve()

    text = readme_md.read_text(encoding="utf-8")
    lines = _wrap_lines(text.splitlines(), width=105)
    pdf_bytes = build_pdf_from_text(lines)
    out_pdf.write_bytes(pdf_bytes)
    print(f"PDF gerado em: {out_pdf}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

