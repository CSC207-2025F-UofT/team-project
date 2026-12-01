package pdf_editor.domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StructureNumberingTest {
    private static PdfDocument.NoteSpan label(Structure kind) { return PdfDocument.NoteSpan.label(kind, false, false, 12, "Times New Roman"); }
    private static PdfDocument.NoteSpan text(String s) { return new PdfDocument.NoteSpan(s, false, false, false, 12); }
    private static PdfDocument.NoteSpan equation() { return PdfDocument.NoteSpan.display("x", true, 12, "Times New Roman"); }

    private static List<String> numbers(List<PdfDocument.NoteSpan> spans) {
        List<String> out = new ArrayList<>();
        for (var s : spans) if (s.structure() != null) out.add(s.structure().texName() + "=" + s.number());
        return out;
    }

    @Test void numbersFollowLatexArticle() {
        var story = List.of(label(Structure.THEOREM), text("before any section"), label(Structure.END), text("\n"),
                label(Structure.SECTION), text("Intro\n"), label(Structure.DEFINITION), text("d"), label(Structure.END),
                text("\n"), label(Structure.THEOREM), text("t"), label(Structure.END), text("\n"), equation(), text("\n"),
                label(Structure.PROOF), text("p"), label(Structure.END), text("\n"), label(Structure.SUBSECTION),
                text("More\n"), label(Structure.SECTION), text("Next\n"), label(Structure.LEMMA), text("l"),
                label(Structure.END), text("\n"), equation(), PdfDocument.NoteSpan.display("y", false, 12, "Times New Roman"));
        assertEquals(List.of("theorem=1", "end=theorem", "section=1", "definition=1.1", "end=definition", "theorem=1.2",
                        "end=theorem", "equation=1", "proof=null", "end=proof", "subsection=1.1", "section=2", "lemma=2.1",
                        "end=lemma", "equation=2", "displaymath=null"),
                numbers(StructureNumbering.number(List.of(), story)));
    }

    @Test void chaptersPartsAndSubsubsectionsNumberLikeLatex() {
        var story = List.of(label(Structure.PART), text("One\n"), label(Structure.CHAPTER), text("Start\n"),
                label(Structure.SECTION), text("S\n"), label(Structure.SUBSECTION), text("T\n"),
                label(Structure.SUBSUBSECTION), text("U\n"), label(Structure.PARAGRAPH), text("V\n"),
                label(Structure.THEOREM), text("t"), label(Structure.END), text("\n"), label(Structure.CHAPTER),
                text("Next\n"), label(Structure.LEMMA), text("l"), label(Structure.END), text("\n"),
                label(Structure.PART), text("Two"));
        assertEquals(List.of("part=I", "chapter=1", "section=1.1", "subsection=1.1.1", "subsubsection=1.1.1.1",
                        "paragraph=null", "theorem=1.1.1", "end=theorem", "chapter=2", "lemma=2.1", "end=lemma", "part=II"),
                numbers(StructureNumbering.number(List.of(), story)));
    }

    @Test void itemsTakeTheirListsLabelsAtEveryDepth() {
        var story = List.of(label(Structure.ENUMERATE), label(Structure.ITEM), text("a\n"), label(Structure.ITEM),
                text("b\n"), label(Structure.ENUMERATE), label(Structure.ITEM), text("b1\n"), label(Structure.ITEM),
                text("b2"), label(Structure.END), text("\n"), label(Structure.ITEM), text("c"), label(Structure.END),
                text("\n"), label(Structure.ITEMIZE), label(Structure.ITEM), text("x\n"), label(Structure.ITEMIZE),
                label(Structure.ITEM), text("y"), label(Structure.END), label(Structure.END), text("\n"),
                label(Structure.BIBLIOGRAPHY), text("\n"), label(Structure.ITEM), text("Knuth\n"), label(Structure.ITEM),
                text("Lamport"));
        assertEquals(List.of("enumerate=null", "item=1.", "item=2.", "enumerate=null", "item=(a)", "item=(b)", "end=enumerate",
                        "item=3.", "end=enumerate", "itemize=null", "item=\u2022", "itemize=null", "item=\u2013", "end=itemize",
                        "end=itemize", "thebibliography=null", "item=[1]", "item=[2]"),
                numbers(StructureNumbering.number(List.of(), story)));
        assertEquals(List.of(Structure.BIBLIOGRAPHY), StructureNumbering.openEnvironments(story), "the bibliography is still open");
    }

    @Test void theContentsListHeadingsWithTheirPages() {
        var pages = StructureNumbering.numberPages(List.of(
                List.of(label(Structure.CONTENTS), text("\n"), label(Structure.SECTION), text("Intro\n"),
                        label(Structure.SUBSECTION), text("Why "), PdfDocument.NoteSpan.formula("x", 12, "Arial"), text(" matters\n")),
                List.of(text("more\n"), label(Structure.SECTION), text("Results"))));
        var entries = StructureNumbering.decode(pages.get(0).get(0).number());
        assertEquals(3, entries.size());
        assertEquals(new StructureNumbering.Entry(Structure.SECTION, "1", "Intro", 1), entries.get(0));
        assertEquals(new StructureNumbering.Entry(Structure.SUBSECTION, "1.1", "Why  matters", 1), entries.get(1));
        assertEquals(new StructureNumbering.Entry(Structure.SECTION, "2", "Results", 2), entries.get(2));
    }

    @Test void aPageContinuesTheNumbersOfThePagesBefore() {
        var before = List.of(label(Structure.SECTION), text("A\n"), label(Structure.THEOREM), text("t\n"), equation());
        var page = List.of(label(Structure.LEMMA), text("l\n"), equation());
        assertEquals(List.of("lemma=1.2", "equation=2"), numbers(StructureNumbering.number(before, page)));
        var pages = StructureNumbering.numberPages(List.of(before, page));
        assertEquals(List.of("lemma=1.2", "equation=2"), numbers(pages.get(1)));
    }

    @Test void textWithoutStructureIsReturnedAsItIs() {
        var story = List.of(text("plain"), PdfDocument.NoteSpan.formula("x^2", 12, "Times New Roman"));
        assertSame(story, StructureNumbering.number(List.of(), story));
    }

    @Test void spansRefuseInconsistentStructure() {
        assertThrows(IllegalArgumentException.class, () -> new PdfDocument.NoteSpan("ab", false, false, false, 12,
                "Times New Roman", null, Structure.THEOREM, null), "a label is one object character");
        assertThrows(IllegalArgumentException.class, () -> text("x").withNumber("1"), "plain text has no number");
        assertThrows(IllegalArgumentException.class, () -> PdfDocument.NoteSpan.label(Structure.EQUATION, false, false, 12, "Arial"));
        assertTrue(label(Structure.SECTION).isObject());
        assertFalse(label(Structure.SECTION).isFormula());
        assertEquals(Structure.THEOREM, Structure.byCommand("theorem").orElseThrow());
        assertEquals(Structure.END, Structure.byCommand("end").orElseThrow());
        assertEquals(Structure.ITEMIZE, Structure.byCommand("itemize").orElseThrow());
        assertTrue(Structure.byCommand("equation").isEmpty(), "display math is typed as $$ or \\[ \\], or chosen");
        assertTrue(Structure.byCommand("frac").isEmpty());
    }
}
