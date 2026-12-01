package pdf_editor.view;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import pdf_editor.domain.PdfDocument;
import pdf_editor.domain.Structure;
import pdf_editor.rendering.DisplayFormula;
import pdf_editor.rendering.InlineObject;
import pdf_editor.rendering.InlineObjects;
import pdf_editor.rendering.NoteTextDocumentFactory;
import pdf_editor.rendering.PdfBodyFlowLayout;
import pdf_editor.rendering.PdfWrapTextLayout;
import pdf_editor.rendering.StructureLabel;

import javax.swing.SwingUtilities;
import javax.swing.text.StyleConstants;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Headings, statements, proofs and display formulas: typed, numbered, laid out like the page, saved. */
@Timeout(60)
class StructureEditingTest {
    private static final String F = PdfDocument.NoteSpan.FORMULA_CHAR;

    private interface EdtTest { void run(InlineNoteEditor editor) throws Exception; }

    private static void onEditor(List<PdfDocument.NoteSpan> spans, EdtTest test) throws Exception {
        Exception[] failure = new Exception[1];
        Error[] error = new Error[1];
        SwingUtilities.invokeAndWait(() -> {
            var editor = new InlineNoteEditor(PdfBodyFlowLayout.displayNote(spans), 1.0, s -> { }, () -> { });
            editor.useBorderlessFrame();
            editor.setSize(Math.round(PdfDocument.BODY_WIDTH), Math.round(PdfDocument.BODY_HEIGHT));
            try { test.run(editor); } catch (Exception e) { failure[0] = e; } catch (Error e) { error[0] = e; }
        });
        if (error[0] != null) throw error[0];
        if (failure[0] != null) throw failure[0];
    }

    private static void type(InlineNoteEditor editor, String keys) {
        for (char c : keys.toCharArray()) editor.replaceSelection(String.valueOf(c));
    }

    private static List<PdfDocument.NoteSpan> spans(InlineNoteEditor editor) { return NoteTextDocumentFactory.toSpans(editor); }

    private static List<String> labels(List<PdfDocument.NoteSpan> spans) {
        List<String> out = new ArrayList<>();
        for (var s : spans) {
            if (s.structure() == null || s.structure().isEnd()) continue;
            InlineObject drawn = InlineObjects.of(s);
            out.add(drawn instanceof StructureLabel l ? l.text().strip() : ((DisplayFormula) drawn).label());
        }
        return out;
    }

    private static PdfDocument.NoteSpan text(String s) { return new PdfDocument.NoteSpan(s, false, false, false, 12); }

    @Test void typedCommandsBecomeLabelsAndStyleTheirParagraph() throws Exception {
        onEditor(List.of(text("")), editor -> {
            type(editor, "\\section Introduction\n");
            type(editor, "\\theorem Every bounded sequence converges\n\\end Plain again.");
            var spans = spans(editor);
            assertEquals(List.of("1", "Theorem 1.1."), labels(spans));
            String plain = editor.getDocument().getText(0, editor.getDocument().getLength());
            assertEquals(F + "Introduction\n" + F + "Every bounded sequence converges" + F + "\nPlain again.", plain,
                    "the commands are gone, only their marks remain; \\end closed the theorem where it was typed");
            var heading = editor.getStyledDocument().getCharacterElement(plain.indexOf("Intro")).getAttributes();
            assertTrue(StyleConstants.isBold(heading));
            var statement = editor.getStyledDocument().getCharacterElement(plain.indexOf("bounded")).getAttributes();
            assertTrue(StyleConstants.isItalic(statement), "theorem text is italic");
            var after = editor.getStyledDocument().getCharacterElement(plain.indexOf("Plain")).getAttributes();
            assertFalse(StyleConstants.isItalic(after), "\\end ends the theorem's style");
            assertFalse(StyleConstants.isBold(after));
            assertEquals(StructureEditing.headingSize(Structure.SECTION, StyleConstants.getFontSize(after)),
                    StyleConstants.getFontSize(heading), "headings are larger than the text");
        });
    }

    @Test void numbersFollowWhenStructureIsAddedOrRemoved() throws Exception {
        onEditor(List.of(text("")), editor -> {
            type(editor, "\\lemma A\n\\theorem B\n");
            assertEquals(List.of("Lemma 1.", "Theorem 2."), labels(spans(editor)));
            editor.setCaretPosition(0);
            editor.insertStructure(Structure.SECTION);
            type(editor, "Start");
            assertEquals(List.of("1", "Lemma 1.1.", "Theorem 1.2."), labels(spans(editor)));
            editor.getDocument().remove(0, 1);   // delete the section's label
            assertEquals(List.of("Lemma 1.", "Theorem 2."), labels(spans(editor)));
        });
    }

    @Test void displayFormulasTakeTheirOwnLine() throws Exception {
        onEditor(List.of(text("")), editor -> {
            type(editor, "Since $$\\int_0^1 x\\,dx$$and \\[a^2+b^2\\]done");
            String plain = editor.getDocument().getText(0, editor.getDocument().getLength());
            assertEquals("Since \n" + F + "\nand \n" + F + "\ndone", plain);
            var spans = spans(editor);
            var displays = spans.stream().filter(s -> s.structure() == Structure.DISPLAY).map(PdfDocument.NoteSpan::math).toList();
            assertEquals(List.of("\\int_0^1 x\\,dx", "a^2+b^2"), displays);
            editor.insertDisplayFormula("E=mc^2", true);
            editor.insertDisplayFormula("F=ma", true);
            assertEquals(List.of("", "", "(1)", "(2)"), labels(spans(editor)), "numbered equations count");
        });
    }

    @Test void proofsEndWithTheirMark() throws Exception {
        onEditor(List.of(text("")), editor -> {
            editor.insertStructure(Structure.PROOF);
            type(editor, "Obvious.");
            editor.insertStructure(Structure.END);
            var spans = spans(editor);
            assertEquals(Structure.PROOF, spans.get(0).structure());
            assertEquals("Obvious.", spans.get(1).text());
            assertEquals(Structure.END, spans.get(2).structure());
            assertEquals("proof", spans.get(2).number(), "it closes the proof");
            assertTrue(((StructureLabel) InlineObjects.of(spans.get(2))).text().contains("\u220E"), "with the square");
        });
    }

    @Test void doubleClickEditsADisplayFormulaAndKeepsItDisplayed() throws Exception {
        onEditor(List.of(text("")), editor -> {
            editor.insertDisplayFormula("x", true);
            editor.setFormulaPrompt(current -> current + "+1");
            editor.editFormula(0);
            var shown = spans(editor).get(0);
            assertEquals(Structure.EQUATION, shown.structure());
            assertEquals("x+1", shown.math());
            assertEquals("1", shown.number());
        });
    }

    @Test void editorAndPageAgreeOnEveryLine() throws Exception {
        var numbered = pdf_editor.domain.StructureNumbering.number(List.of(), StructureNumberingSample.document());
        onEditor(numbered, editor -> {
            editor.doLayout();
            int offset = 0;
            for (var line : PdfWrapTextLayout.page(numbered, 0, List.of()).lines()) {
                for (var segment : line.segments()) {
                    Rectangle2D typed = editor.modelToView2D(offset);
                    assertEquals(segment.x(), PdfDocument.BODY_LEFT + typed.getX(), 0.5, "piece at " + offset + " moved sideways");
                    // Swing reports the row's box for every piece: the rows must match the page's lines
                    assertEquals(line.top(), PdfDocument.BODY_TOP + typed.getY(), 0.5, "row of " + offset + " moved up or down");
                    assertEquals(line.height(), typed.getHeight(), 0.5, "row of " + offset + " changed height");
                    offset += segment.text().length();
                }
                offset = nextLine(numbered, offset);
            }
        });
    }

    // the page layout skips the newline that ends a paragraph
    private static int nextLine(List<PdfDocument.NoteSpan> spans, int offset) {
        String text = pdf_editor.domain.NoteSpans.plainText(spans);
        return offset < text.length() && text.charAt(offset) == '\n' ? offset + 1 : offset;
    }

    @Test void pagesNumberOnFromTheOnesBefore() {
        var doc = new pdf_editor.use_case.DocumentEditor();
        doc.updateFlowingBody(0, List.of(List.of(PdfDocument.NoteSpan.label(Structure.THEOREM, false, true, 12,
                "Times New Roman"), text("first"))));
        var second = List.of(PdfDocument.NoteSpan.label(Structure.THEOREM, false, true, 12, "Times New Roman"), text("second"));
        doc.addPage();
        var pages = PdfWrapTextLayout.paginate(second, doc.snapshot(), 1);
        assertEquals("2", pages.get(0).get(0).number());
    }

    @Test void savedFilesKeepStructureAndNumberItAgain() throws Exception {
        var spans = StructureNumberingSample.document();
        String tex = pdf_editor.data_access.TexCodecAccess.spans(spans);
        assertTrue(tex.contains("\\mlx{Times New Roman}{17}{b}{section}{}"), tex);
        assertTrue(tex.contains("{equation}{"), tex);
        var back = pdf_editor.data_access.TexCodecAccess.parseSpans(tex);
        assertEquals(spans.size(), back.size());
        for (int i = 0; i < spans.size(); i++) {
            assertEquals(spans.get(i).structure(), back.get(i).structure(), "span " + i);
            assertEquals(spans.get(i).math(), back.get(i).math());
            assertEquals(spans.get(i).text(), back.get(i).text());
        }
    }

    /** One page with every kind of structure. */
    static final class StructureNumberingSample {
        static List<PdfDocument.NoteSpan> document() {
            String times = "Times New Roman";
            return List.of(
                    PdfDocument.NoteSpan.label(Structure.SECTION, true, false, 17, times),
                    new PdfDocument.NoteSpan("Limits\n", true, false, false, 17, times),
                    PdfDocument.NoteSpan.label(Structure.DEFINITION, false, false, 12, times),
                    new PdfDocument.NoteSpan("A sequence converges to a limit when its terms get as close as we like "
                            + "and stay there, which is long enough to wrap.\n", false, false, false, 12, times),
                    PdfDocument.NoteSpan.display("\\lim_{n\\to\\infty} a_n = L", true, 12, times),
                    new PdfDocument.NoteSpan("\n", false, false, false, 12, times),
                    PdfDocument.NoteSpan.label(Structure.THEOREM, false, true, 12, times),
                    new PdfDocument.NoteSpan("Every bounded monotone sequence ", false, true, false, 12, times),
                    PdfDocument.NoteSpan.formula("a_n", 12, times),
                    new PdfDocument.NoteSpan(" converges.\n", false, true, false, 12, times),
                    PdfDocument.NoteSpan.label(Structure.PROOF, false, false, 12, times),
                    new PdfDocument.NoteSpan("By completeness.", false, false, false, 12, times),
                    PdfDocument.NoteSpan.label(Structure.END, false, false, 12, times),
                    new PdfDocument.NoteSpan("\nThe end.", false, false, false, 12, times));
        }
    }
}
