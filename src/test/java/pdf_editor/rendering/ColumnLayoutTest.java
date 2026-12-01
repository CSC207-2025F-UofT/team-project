package pdf_editor.rendering;

import org.junit.jupiter.api.Test;
import pdf_editor.domain.NoteSpans;
import pdf_editor.domain.PdfDocument;
import pdf_editor.domain.Structure;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Column layouts on the page: balanced multicols, minipages in a row, and columns running onto the next page. */
class ColumnLayoutTest {
    private static final String TIMES = "Times New Roman";

    private static ColumnLayout.Column multicols(int n) { return new ColumnLayout.Column(0, n, 0, "", ParagraphFormats.Align.LEFT); }
    private static ColumnLayout.Column box(int box, String width) {
        return new ColumnLayout.Column(0, 0, box, width, ParagraphFormats.Align.LEFT);
    }

    @Test void multicolsBalanceTheirParagraphs() {
        var group = List.of(multicols(2), multicols(2), multicols(2), multicols(2));
        var placed = ColumnLayout.place(437, group, new int[] {30, 10, 20, 20});
        assertEquals(40, placed.height(), "30+10 | 20+20");
        assertArrayEquals(new int[] {0, 30, 0, 20}, placed.y());
        int width = ColumnLayout.widths(437, group)[0];
        assertEquals((437 - ColumnLayout.GAP) / 2, width);
        assertArrayEquals(new int[] {0, 0, width + ColumnLayout.GAP, width + ColumnLayout.GAP}, placed.x());
        assertEquals(60, ColumnLayout.place(437, List.of(multicols(3), multicols(3)), new int[] {60, 5}).height());
    }

    @Test void minipagesShareTheRow() {
        var group = List.of(box(0, "0.4\\textwidth"), box(0, "0.4\\textwidth"), box(1, "3cm"));
        int[] widths = ColumnLayout.widths(400, group);
        assertEquals(160, widths[0]);
        assertEquals(Math.round(3 * 72 / 2.54f), widths[2], 1);
        var placed = ColumnLayout.place(400, group, new int[] {10, 12, 50});
        assertArrayEquals(new int[] {0, 10, 0}, placed.y(), "each box stacks its own paragraphs");
        assertEquals(400 - widths[2], placed.x()[2], "spread over the row, as with \\hfill");
        assertEquals(50, placed.height());
        var centred = new ColumnLayout.Column(0, 0, 0, "100pt", ParagraphFormats.Align.CENTER);
        assertEquals(150, ColumnLayout.place(400, List.of(centred), new int[] {5}).x()[0], "a lone box follows the alignment");
    }

    @Test void multicolsRunOntoTheNextPageAndKeepTheirColumnsThere() {
        List<PdfDocument.NoteSpan> story = new ArrayList<>();
        story.add(PdfDocument.NoteSpan.label(Structure.MULTICOLS, "2", false, false, 12, TIMES));
        for (int i = 1; i <= 140; i++) story.add(new PdfDocument.NoteSpan("Entry number " + i + "\n", false, false, false, 12));
        story.add(PdfDocument.NoteSpan.label(Structure.END, false, false, 12, TIMES));
        story.add(new PdfDocument.NoteSpan("\nafter", false, false, false, 12));
        var pages = PdfWrapTextLayout.paginate(story, new PdfDocument(), 0);
        assertTrue(pages.size() >= 2, "too long for one page even in two columns");
        String first = NoteSpans.plainText(pages.get(0));
        assertTrue(first.endsWith("\n"), "a page breaks between paragraphs of the columns");
        int onFirst = first.split("Entry").length - 1;
        assertTrue(onFirst > 60, "both columns of the first page are filled: " + onFirst);
        var second = PdfWrapTextLayout.page(pages.get(0), pages.get(1), 0, List.of());
        float middle = PdfDocument.BODY_LEFT + PdfDocument.BODY_WIDTH / 2;
        assertTrue(second.lines().stream().anyMatch(l -> !l.segments().isEmpty() && l.segments().get(0).x() > middle),
                "still two columns on the next page");
        assertEquals(NoteSpans.plainText(pages.get(1)).length(), second.until());
    }
}
