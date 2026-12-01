package pdf_editor.domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tables as LaTeX, pictures, captions numbered by their float, and the spans that carry them. */
class TablesAndFloatsTest {
    private static final String TIMES = "Times New Roman";

    @Test void aTableReadsBackFromTheLatexItWrites() {
        Tabular t = Tabular.empty(2, 3).withAlign(1, Tabular.Align.CENTER).withAlign(2, Tabular.Align.RIGHT)
                .withCell(0, 0, "Name").withCell(0, 1, "$x^2$").withCell(1, 2, "a \\& b");
        assertEquals("{lcr}\\hline Name & $x^2$ &  \\\\ \\hline  &  & a \\& b \\\\ \\hline", t.toLatex());
        assertEquals(t, Tabular.parse(t.toLatex()));
        Tabular grid = t.withLines(Tabular.Lines.GRID);
        assertEquals("|l|c|r|", grid.spec());
        assertEquals(Tabular.Lines.GRID, Tabular.parse(grid.toLatex()).lines());
        assertEquals(t.withLines(Tabular.Lines.NONE), Tabular.parse(t.withLines(Tabular.Lines.NONE).toLatex()));
    }

    @Test void handWrittenTablesAreRead() {
        Tabular t = Tabular.parse("{@{}p{3cm}*{2}{c}|r@{}}\\toprule a & {b & c} & $x & y$ & d\\\\\\midrule e & f\\\\ \\bottomrule");
        assertEquals(List.of(Tabular.Align.LEFT, Tabular.Align.CENTER, Tabular.Align.CENTER, Tabular.Align.RIGHT), t.columns());
        assertEquals(List.of(false, false, false, true, false), t.verticalRules());
        assertEquals(List.of("a", "{b & c}", "$x & y$", "d"), t.rows().get(0), "& inside braces or math is not a column");
        assertEquals(List.of("e", "f", "", ""), t.rows().get(1), "short rows are filled");
        assertEquals(List.of(true, true, true), t.horizontalRules());
        assertThrows(IllegalArgumentException.class, () -> Tabular.parse("a & b"));
    }

    @Test void rowsAndColumnsComeAndGoWithTheirRules() {
        Tabular t = Tabular.empty(2, 2);   // rules above, under the first row, below
        assertEquals(List.of(true, true, true), t.horizontalRules());
        Tabular more = t.withRowAt(2);
        assertEquals(3, more.rows().size());
        assertEquals(List.of(true, true, false, true), more.horizontalRules(), "the bottom rule stays at the bottom");
        assertEquals(t, more.withoutRow(2));
        Tabular wider = t.withLines(Tabular.Lines.GRID).withColumnAt(1);
        assertEquals(3, wider.columns().size());
        assertEquals(Tabular.Lines.GRID, wider.lines(), "a grid stays a grid");
        assertEquals(2, wider.withoutColumn(0).columns().size());
        assertEquals(1, Tabular.empty(1, 1).withoutRow(0).rows().size(), "the last row stays");
    }

    @Test void picturesKeepTheirBytesAndSize() {
        Picture p = new Picture(new byte[] {1, 2, 3}, 120.5f, 80f);
        Picture back = Picture.decode(p.encode());
        assertEquals(p, back);
        assertEquals(120.5f, back.width());
        assertThrows(IllegalArgumentException.class, () -> new Picture(new byte[0], 1, 1));
    }

    @Test void captionsAreNumberedByTheirFloat() {
        List<PdfDocument.NoteSpan> story = new ArrayList<>();
        for (Structure kind : List.of(Structure.FIGURE, Structure.TABLE, Structure.FIGURE)) {
            story.add(PdfDocument.NoteSpan.label(kind, false, false, 12, TIMES));
            story.add(PdfDocument.NoteSpan.label(Structure.CAPTION, false, false, 12, TIMES));
            story.add(PdfDocument.NoteSpan.label(Structure.END, false, false, 12, TIMES));
        }
        story.add(PdfDocument.NoteSpan.label(Structure.CAPTION, false, false, 12, TIMES));   // outside: none
        story.add(PdfDocument.NoteSpan.label(Structure.CHAPTER, true, false, 12, TIMES));
        story.add(PdfDocument.NoteSpan.label(Structure.TABLE, false, false, 12, TIMES));
        story.add(PdfDocument.NoteSpan.label(Structure.CAPTION, false, false, 12, TIMES));
        List<String> numbers = new ArrayList<>();
        for (var s : StructureNumbering.number(List.of(), story)) if (s.structure() == Structure.CAPTION) numbers.add(s.number());
        assertEquals(java.util.Arrays.asList("Figure 1", "Table 1", "Figure 2", null, "Table 1.1"), numbers);
    }

    @Test void spansCarrySourceExactlyWhenTheirKindHasOne() {
        var multicols = PdfDocument.NoteSpan.label(Structure.MULTICOLS, false, false, 12, TIMES);
        assertEquals("2", multicols.source(), "the default argument");
        assertEquals("0.3\\linewidth", PdfDocument.NoteSpan.label(Structure.MINIPAGE, "0.3\\linewidth", false, false, 12, TIMES).source());
        assertFalse(multicols.isFormula());
        assertThrows(IllegalArgumentException.class, () -> PdfDocument.NoteSpan.label(Structure.TABULAR, false, false, 12, TIMES));
        assertThrows(IllegalArgumentException.class, () -> PdfDocument.NoteSpan.block(Structure.FIGURE, "x", 12, TIMES));
        var table = PdfDocument.NoteSpan.block(Structure.TABULAR, "{l}a", 12, TIMES);
        assertFalse(table.isFormula(), "a table is no formula");
        assertTrue(table.isObject());
        assertEquals(List.of(Structure.MULTICOLS), StructureNumbering.openEnvironments(List.of(multicols)));
        assertEquals(multicols, StructureNumbering.openBegins(List.of(multicols)).get(0), "with its argument");
    }
}
