#!/usr/bin/env python3
"""Genera la guía de trabajo del equipo en PDF a partir del Markdown."""

from __future__ import annotations

import html
import re
from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (
    BaseDocTemplate,
    Frame,
    HRFlowable,
    PageBreak,
    PageTemplate,
    Paragraph,
    Preformatted,
    Spacer,
    Table,
    TableStyle,
)
from reportlab.platypus.tableofcontents import TableOfContents

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "docs" / "guia-trabajo-equipo.md"
OUTPUT = ROOT / "docs" / "guia-trabajo-equipo.pdf"

TEAL = colors.HexColor("#0F4C5C")
TEAL_LIGHT = colors.HexColor("#E8F1F4")
INK = colors.HexColor("#1F2933")
MUTED = colors.HexColor("#5B6B73")
LINE = colors.HexColor("#D6E2E8")
CODE_BG = colors.HexColor("#F2F6F8")


def register_fonts() -> tuple[str, str, str, str]:
    candidates = [
        (
            Path("/System/Library/Fonts/Supplemental/Arial.ttf"),
            Path("/System/Library/Fonts/Supplemental/Arial Bold.ttf"),
            Path("/System/Library/Fonts/Supplemental/Arial Italic.ttf"),
            Path("/System/Library/Fonts/Supplemental/Arial Bold Italic.ttf"),
        ),
        (
            Path("/Library/Fonts/Arial Unicode.ttf"),
            Path("/Library/Fonts/Arial Unicode.ttf"),
            Path("/Library/Fonts/Arial Unicode.ttf"),
            Path("/Library/Fonts/Arial Unicode.ttf"),
        ),
        (
            Path("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"),
            Path("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"),
            Path("/usr/share/fonts/truetype/dejavu/DejaVuSans-Oblique.ttf"),
            Path("/usr/share/fonts/truetype/dejavu/DejaVuSans-BoldOblique.ttf"),
        ),
    ]
    for regular, bold, italic, bold_italic in candidates:
        if regular.exists() and bold.exists() and italic.exists() and bold_italic.exists():
            pdfmetrics.registerFont(TTFont("Guide", str(regular)))
            pdfmetrics.registerFont(TTFont("Guide-Bold", str(bold)))
            pdfmetrics.registerFont(TTFont("Guide-Italic", str(italic)))
            pdfmetrics.registerFont(TTFont("Guide-BoldItalic", str(bold_italic)))
            pdfmetrics.registerFontFamily(
                "Guide",
                normal="Guide",
                bold="Guide-Bold",
                italic="Guide-Italic",
                boldItalic="Guide-BoldItalic",
            )
            return "Guide", "Guide-Bold", "Guide-Italic", "Guide-BoldItalic"
    return "Helvetica", "Helvetica-Bold", "Helvetica-Oblique", "Helvetica-BoldOblique"


FONT, FONT_BOLD, FONT_ITALIC, FONT_BOLD_ITALIC = register_fonts()


def build_styles() -> dict[str, ParagraphStyle]:
    base = getSampleStyleSheet()
    styles: dict[str, ParagraphStyle] = {}

    styles["GTitle"] = ParagraphStyle(
        "GTitle",
        parent=base["Title"],
        fontName=FONT_BOLD,
        fontSize=30,
        leading=36,
        textColor=TEAL,
        alignment=TA_CENTER,
        spaceAfter=6,
    )
    styles["GSubtitle"] = ParagraphStyle(
        "GSubtitle",
        parent=base["Normal"],
        fontName=FONT,
        fontSize=15,
        leading=20,
        textColor=INK,
        alignment=TA_CENTER,
        spaceAfter=4,
    )
    styles["GSmall"] = ParagraphStyle(
        "GSmall",
        parent=base["Normal"],
        fontName=FONT,
        fontSize=8.5,
        leading=12,
        textColor=MUTED,
        alignment=TA_CENTER,
    )
    styles["GH1"] = ParagraphStyle(
        "GH1",
        parent=base["Heading1"],
        fontName=FONT_BOLD,
        fontSize=20,
        leading=24,
        textColor=TEAL,
        spaceBefore=4,
        spaceAfter=10,
        keepWithNext=True,
    )
    styles["GH2"] = ParagraphStyle(
        "GH2",
        parent=base["Heading2"],
        fontName=FONT_BOLD,
        fontSize=14,
        leading=18,
        textColor=TEAL,
        spaceBefore=12,
        spaceAfter=6,
        keepWithNext=True,
    )
    styles["GH3"] = ParagraphStyle(
        "GH3",
        parent=base["Heading3"],
        fontName=FONT_BOLD,
        fontSize=11.5,
        leading=15,
        textColor=INK,
        spaceBefore=8,
        spaceAfter=4,
        keepWithNext=True,
    )
    styles["GH1NoTOC"] = ParagraphStyle(
        "GH1NoTOC",
        parent=styles["GH1"],
    )
    styles["GBody"] = ParagraphStyle(
        "GBody",
        parent=base["BodyText"],
        fontName=FONT,
        fontSize=10.2,
        leading=14.8,
        textColor=INK,
        alignment=TA_JUSTIFY,
        spaceAfter=6,
    )
    styles["GBullet"] = ParagraphStyle(
        "GBullet",
        parent=styles["GBody"],
        leftIndent=16,
        bulletIndent=4,
        spaceAfter=2.5,
        alignment=TA_LEFT,
    )
    styles["GCode"] = ParagraphStyle(
        "GCode",
        parent=base["Code"],
        fontName="Courier",
        fontSize=8.2,
        leading=10.5,
        textColor=colors.HexColor("#102A33"),
        backColor=CODE_BG,
        borderColor=LINE,
        borderWidth=0.5,
        borderPadding=6,
        leftIndent=6,
        rightIndent=6,
        spaceBefore=2,
        spaceAfter=8,
    )
    styles["GTableHeader"] = ParagraphStyle(
        "GTableHeader",
        parent=base["Normal"],
        fontName=FONT_BOLD,
        fontSize=8.5,
        leading=11,
        textColor=colors.white,
    )
    styles["GTableCell"] = ParagraphStyle(
        "GTableCell",
        parent=base["Normal"],
        fontName=FONT,
        fontSize=8.4,
        leading=11,
        textColor=INK,
    )
    styles["GQuote"] = ParagraphStyle(
        "GQuote",
        parent=base["Normal"],
        fontName=FONT_ITALIC,
        fontSize=9.8,
        leading=14,
        textColor=INK,
        leftIndent=8,
        rightIndent=8,
    )
    styles["TOC1"] = ParagraphStyle(
        "TOC1",
        parent=base["Normal"],
        fontName=FONT_BOLD,
        fontSize=10.5,
        leading=14.5,
        textColor=TEAL,
        spaceBefore=2,
        spaceAfter=0,
    )
    styles["TOC2"] = ParagraphStyle(
        "TOC2",
        parent=base["Normal"],
        fontName=FONT,
        fontSize=9.2,
        leading=12,
        textColor=colors.HexColor("#334E5A"),
        leftIndent=14,
        spaceBefore=0,
        spaceAfter=0,
    )
    return styles


STYLES = build_styles()


def render_inline(text: str) -> str:
    """Convierte un subconjunto de Markdown a etiquetas soportadas por ReportLab."""
    tokens = re.split(r"(`[^`]+`)", text)
    rendered: list[str] = []
    for token in tokens:
        if token.startswith("`") and token.endswith("`") and len(token) >= 2:
            code = html.escape(token[1:-1])
            rendered.append(f'<font name="Courier" size="8.8" color="#0F4C5C">{code}</font>')
            continue
        escaped = html.escape(token)
        escaped = re.sub(
            r"\[([^\]]+)\]\(([^)]+)\)",
            r'<link href="\2" color="#0F6B7A">\1</link>',
            escaped,
        )
        escaped = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", escaped)
        escaped = re.sub(r"(?<!\*)\*(?!\*)(.+?)(?<!\*)\*(?!\*)", r"<i>\1</i>", escaped)
        rendered.append(escaped)
    return "".join(rendered)


def build_table(lines: list[str]) -> Table:
    rows: list[list[str]] = []
    for line in lines:
        stripped = line.strip().strip("|")
        if re.match(r"^:?-{2,}", stripped.replace(" ", "")):
            continue
        rows.append([cell.strip() for cell in stripped.split("|")])
    if not rows:
        return Spacer(1, 1)

    columns = max(len(row) for row in rows)
    normalized = [row + [""] * (columns - len(row)) for row in rows]
    header, body = normalized[0], normalized[1:]

    data = [[Paragraph(render_inline(cell), STYLES["GTableHeader"]) for cell in header]]
    for row in body:
        data.append([Paragraph(render_inline(cell), STYLES["GTableCell"]) for cell in row])

    available = A4[0] - 4 * cm
    weights: list[int] = []
    for index in range(columns):
        longest = max(len(row[index]) for row in normalized)
        weights.append(max(7, min(longest, 42)))
    total = sum(weights)
    widths = [available * weight / total for weight in weights]

    table = Table(data, colWidths=widths, repeatRows=1)
    table.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (-1, 0), TEAL),
                ("VALIGN", (0, 0), (-1, -1), "TOP"),
                ("GRID", (0, 0), (-1, -1), 0.4, LINE),
                ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, colors.HexColor("#F7FAFB")]),
                ("LEFTPADDING", (0, 0), (-1, -1), 4),
                ("RIGHTPADDING", (0, 0), (-1, -1), 4),
                ("TOPPADDING", (0, 0), (-1, -1), 3),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 3),
            ]
        )
    )
    return table


def build_quote(text: str) -> Table:
    paragraph = Paragraph(render_inline(text), STYLES["GQuote"])
    table = Table([[paragraph]], colWidths=[A4[0] - 4 * cm])
    table.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (-1, -1), TEAL_LIGHT),
                ("LINEBEFORE", (0, 0), (0, -1), 3, TEAL),
                ("LEFTPADDING", (0, 0), (-1, -1), 8),
                ("RIGHTPADDING", (0, 0), (-1, -1), 8),
                ("TOPPADDING", (0, 0), (-1, -1), 6),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
            ]
        )
    )
    return table


class GuideDoc(BaseDocTemplate):
    def __init__(self, filename: str, **kwargs):
        super().__init__(filename, **kwargs)
        frame = Frame(
            2 * cm,
            1.8 * cm,
            A4[0] - 4 * cm,
            A4[1] - 3.8 * cm,
            id="normal",
            leftPadding=0,
            rightPadding=0,
            topPadding=0,
            bottomPadding=0,
        )
        self.addPageTemplates(
            [PageTemplate(id="main", frames=[frame], onPage=self.header_footer)]
        )
        self._toc_seq = 0

    def header_footer(self, canvas, doc) -> None:
        canvas.saveState()
        if doc.page == 1:
            canvas.setFillColor(TEAL)
            canvas.rect(0, A4[1] - 0.8 * cm, A4[0], 0.8 * cm, fill=1, stroke=0)
        else:
            canvas.setFont(FONT, 8)
            canvas.setFillColor(MUTED)
            canvas.drawString(2 * cm, A4[1] - 1.25 * cm, "ActivaApp · Guía de trabajo del equipo")
            canvas.drawRightString(A4[0] - 2 * cm, A4[1] - 1.25 * cm, "v1.0")
            canvas.setStrokeColor(LINE)
            canvas.setLineWidth(0.5)
            canvas.line(2 * cm, A4[1] - 1.45 * cm, A4[0] - 2 * cm, A4[1] - 1.45 * cm)
        canvas.setFont(FONT, 8)
        canvas.setFillColor(MUTED)
        canvas.drawCentredString(A4[0] / 2, 1.15 * cm, f"Página {doc.page}")
        canvas.restoreState()

    def afterFlowable(self, flowable) -> None:
        if not isinstance(flowable, Paragraph):
            return
        style = flowable.style.name
        if style not in ("GH1", "GH2"):
            return
        level = 0 if style == "GH1" else 1
        text = flowable.getPlainText()
        slug = re.sub(r"[^a-z0-9]+", "-", text.lower()).strip("-")[:60] or "seccion"
        key = f"toc-{level}-{slug}"
        self.canv.bookmarkPage(key)
        self.canv.addOutlineEntry(text, key, level=level, closed=False)
        self.notify("TOCEntry", (level, text, self.page, key))


def parse_markdown(text: str) -> list:
    lines = text.splitlines()
    story: list = []
    index = 0

    while index < len(lines):
        raw = lines[index]
        stripped = raw.strip()

        if not stripped:
            index += 1
            continue

        if stripped.startswith("```"):
            index += 1
            code_lines: list[str] = []
            while index < len(lines) and not lines[index].strip().startswith("```"):
                code_lines.append(lines[index])
                index += 1
            index += 1
            code = "\n".join(code_lines)
            story.append(Preformatted(code, STYLES["GCode"]))
            story.append(Spacer(1, 2))
            continue

        if stripped.startswith("|"):
            table_lines: list[str] = []
            while index < len(lines) and lines[index].strip().startswith("|"):
                table_lines.append(lines[index])
                index += 1
            story.append(build_table(table_lines))
            story.append(Spacer(1, 6))
            continue

        if stripped.startswith("#"):
            match = re.match(r"^(#{1,3})\s+(.*)$", stripped)
            if match:
                level = len(match.group(1))
                heading = match.group(2)
                if level == 1:
                    if story and not isinstance(story[-1], PageBreak):
                        story.append(PageBreak())
                    story.append(Paragraph(render_inline(heading), STYLES["GH1"]))
                elif level == 2:
                    story.append(Paragraph(render_inline(heading), STYLES["GH2"]))
                else:
                    story.append(Paragraph(render_inline(heading), STYLES["GH3"]))
                index += 1
                continue

        if stripped == "---":
            story.append(
                HRFlowable(
                    width="100%",
                    thickness=0.7,
                    color=colors.HexColor("#C9D6DD"),
                    spaceBefore=8,
                    spaceAfter=8,
                )
            )
            index += 1
            continue

        if stripped.startswith(">"):
            quote_lines: list[str] = []
            while index < len(lines) and lines[index].strip().startswith(">"):
                quote_lines.append(lines[index].strip()[1:].strip())
                index += 1
            story.append(build_quote(" ".join(quote_lines)))
            story.append(Spacer(1, 6))
            continue

        if re.match(r"^[-*]\s+", stripped):
            while index < len(lines) and re.match(r"^[-*]\s+", lines[index].strip()):
                item = re.sub(r"^[-*]\s+", "", lines[index].strip())
                story.append(
                    Paragraph(render_inline(item), STYLES["GBullet"], bulletText="•")
                )
                index += 1
            story.append(Spacer(1, 3))
            continue

        if re.match(r"^\d+\.\s+", stripped):
            while index < len(lines) and re.match(r"^\d+\.\s+", lines[index].strip()):
                match = re.match(r"^(\d+)\.\s+(.*)$", lines[index].strip())
                if match:
                    story.append(
                        Paragraph(
                            render_inline(match.group(2)),
                            STYLES["GBullet"],
                            bulletText=f"{match.group(1)}.",
                        )
                    )
                index += 1
            story.append(Spacer(1, 3))
            continue

        paragraph_lines: list[str] = []
        while index < len(lines):
            candidate = lines[index].strip()
            if (
                not candidate
                or candidate.startswith("#")
                or candidate.startswith("```")
                or candidate.startswith("|")
                or candidate.startswith(">")
                or candidate == "---"
                or re.match(r"^[-*]\s+", candidate)
                or re.match(r"^\d+\.\s+", candidate)
            ):
                break
            paragraph_lines.append(candidate)
            index += 1
        if paragraph_lines:
            story.append(Paragraph(render_inline(" ".join(paragraph_lines)), STYLES["GBody"]))

    return story


def build_title_page() -> list:
    story: list = [Spacer(1, 4.2 * cm)]
    story.append(Paragraph("ActivaApp", STYLES["GTitle"]))
    story.append(Paragraph("Guía de trabajo del equipo", STYLES["GSubtitle"]))
    story.append(Spacer(1, 0.7 * cm))
    story.append(
        HRFlowable(width="45%", thickness=2, color=TEAL, spaceBefore=0, spaceAfter=18)
    )

    info = [
        ["Repositorio", "github.com/activaapp-dev/activaApp-backend"],
        ["Versión", "1.0"],
        ["Fecha", "11 de noviembre de 2026"],
        ["Alcance", "MVP ActivaApp"],
        ["Estado", "Vigente"],
    ]
    table = Table(
        [[Paragraph(f"<b>{key}</b>", STYLES["GTableCell"]), Paragraph(value, STYLES["GTableCell"])] for key, value in info],
        colWidths=[3.6 * cm, 11.4 * cm],
    )
    table.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (0, -1), TEAL_LIGHT),
                ("TEXTCOLOR", (0, 0), (0, -1), TEAL),
                ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
                ("LINEBELOW", (0, 0), (-1, -1), 0.4, LINE),
                ("LEFTPADDING", (0, 0), (-1, -1), 8),
                ("RIGHTPADDING", (0, 0), (-1, -1), 8),
                ("TOPPADDING", (0, 0), (-1, -1), 6),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
            ]
        )
    )
    story.append(table)
    story.append(Spacer(1, 2.2 * cm))
    story.append(
        Paragraph(
            "Documento interno. Léelo antes de implementar tu primer módulo.",
            STYLES["GSmall"],
        )
    )
    story.append(PageBreak())
    return story


def main() -> None:
    markdown = SOURCE.read_text(encoding="utf-8")
    story = build_title_page()

    story.append(Paragraph("Contenido", STYLES["GH1NoTOC"]))
    story.append(Spacer(1, 0.3 * cm))
    toc = TableOfContents()
    toc.levelStyles = [STYLES["TOC1"], STYLES["TOC2"]]
    toc.dotsMinLevel = 0
    story.append(toc)
    story.append(PageBreak())

    story.extend(parse_markdown(markdown))

    doc = GuideDoc(
        str(OUTPUT),
        pagesize=A4,
        title="ActivaApp — Guía de trabajo del equipo",
        author="Equipo ActivaApp",
        subject="Guía de trabajo, flujo spec-driven y convenciones del MVP",
        creator="scripts/build-guia-pdf.py",
    )
    doc.multiBuild(story)
    print(f"PDF generado: {OUTPUT}")


if __name__ == "__main__":
    main()
