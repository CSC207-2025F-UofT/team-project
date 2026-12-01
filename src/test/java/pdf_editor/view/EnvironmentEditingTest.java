package pdf_editor.view;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pdf_editor.domain.NoteSpans;
import pdf_editor.domain.PdfDocument;
import pdf_editor.domain.Structure;
import pdf_editor.domain.StructureNumbering;
import pdf_editor.rendering.ContentsBlock;
import pdf_editor.rendering.InlineObjects;
import pdf_editor.rendering.NoteTextDocumentFactory;
import pdf_editor.rendering.ParagraphFormats;
import pdf_editor.rendering.PdfBodyFlowLayout;
import pdf_editor.rendering.PdfWrapTextLayout;

import javax.swing.SwingUtilities;
import javax.swing.text.StyleConstants;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** \begin … \end environments, items, title lines and the contents: typed, laid out like the page, saved. */
@Timeout(60)
class EnvironmentEditingTest {
    private static final String F = PdfDocument.NoteSpan.FORMULA_CHAR;

    private interface EdtTest { void run(InlineNoteEditor editor) throws Exception; }

    private static void onEditor(List<PdfDocument.NoteSpan> spans, double zoom, EdtTest test) throws Exception {
        Throwable[] failure = new Throwable[1];
        SwingUtilities.invokeAndWait(() -> {
            var editor = new InlineNoteEditor(PdfBodyFlowLayout.displayNote(spans), zoom, s -> { }, () -> { });
            editor.useBorderlessFrame();
            editor.setSize(Math.round(PdfDocument.BODY_WIDTH * (float) zoom), Math.round(PdfDocument.BODY_HEIGHT * (float) zoom));
            try { test.run(editor); } catch (Throwable t) { failure[0] = t; }
        });
        if (failure[0] instanceof Exception e) throw e;
        if (failure[0] instanceof Error e) throw e;
    }

    private static final List<PdfDocument.NoteSpan> EMPTY = List.of(new PdfDocument.NoteSpan("", false, false, false, 16));

    // what keys do: characters go in as typed, Enter runs the action Enter is bound to
    private static void type(InlineNoteEditor editor, String keys) {
        var enter = editor.getActionMap().get(javax.swing.text.DefaultEditorKit.insertBreakAction);
        for (char c : keys.toCharArray()) {
            if (c == '\n') enter.actionPerformed(new java.awt.event.ActionEvent(editor, java.awt.event.ActionEvent.ACTION_PERFORMED, "\n"));
            else editor.replaceSelection(String.valueOf(c));
        }
    }

    private static List<PdfDocument.NoteSpan> spans(InlineNoteEditor editor) { return NoteTextDocumentFactory.toSpans(editor); }

    private static String text(InlineNoteEditor editor) throws Exception {
        return editor.getDocument().getText(0, editor.getDocument().getLength());
    }

    private static List<String> kinds(List<PdfDocument.NoteSpan> spans) {
        List<String> out = new ArrayList<>();
        for (var s : spans) if (s.structure() != null) out.add(s.structure().texName() + (s.number() == null ? "" : "=" + s.number()));
        return out;
    }

    // every piece of every line: where the editor draws it (back in page points) and where the page does
    private static void assertSameLines(InlineNoteEditor editor, double zoom) throws Exception {
        editor.doLayout();
        var page = StructureNumbering.number(List.of(), spans(editor));
        String plain = NoteSpans.plainText(page);
        int offset = 0;
        for (var line : PdfWrapTextLayout.page(page, 0, List.of()).lines()) {
            for (var segment : line.segments()) {
                Rectangle2D typed = editor.modelToView2D(offset);
                assertEquals(segment.x(), PdfDocument.BODY_LEFT + typed.getX() / zoom, 1.0,
                        "piece at " + offset + " (" + segment.text().strip() + ") moved sideways at zoom " + zoom);
                assertEquals(line.top(), PdfDocument.BODY_TOP + typed.getY() / zoom, 1.0,
                        "row of " + offset + " moved up or down at zoom " + zoom);
                offset += segment.text().length();
            }
            if (offset < plain.length() && plain.charAt(offset) == '\n') offset++;
        }
    }

    private static final String WORDS = "words that go on and on until they wrap onto another line of the page for sure";

    @ParameterizedTest
    @ValueSource(doubles = {0.8, 1.0, 1.5})
    void listsQuotesCentringAndTitlesLookTheSameWhileEditing(double zoom) throws Exception {
        onEditor(EMPTY, zoom, editor -> {
            type(editor, "\\title A Long Document Title\n\\author Ada Lovelace\n");
            type(editor, "Intro " + WORDS + ".\n");
            type(editor, "\\begin{itemize}First " + WORDS + "\nSecond\n\\begin{enumerate}Inner " + WORDS + "\nTwo\n\n");
            type(editor, "Back in the outer list\n\n");
            type(editor, "\\begin{quote}Quoted " + WORDS + ".\n\\end ");
            type(editor, "\\begin{center}Centred line\nand another " + WORDS + "\n\\end ");
            type(editor, "\\begin{flushright}Right\n\\end ");
            type(editor, "\\begin{description}Term " + WORDS + "\n\n");
            type(editor, "Plain text again.");
            assertSameLines(editor, zoom);
        });
    }

    @Test void typingBuildsTheStructure() throws Exception {
        onEditor(EMPTY, 1.0, editor -> {
            type(editor, "\\begin{enumerate}a\nb\n\nafter");
            assertEquals(List.of("enumerate", "item=1.", "item=2.", "end=enumerate"), kinds(spans(editor)),
                    "Enter starts the next item; Enter on an empty one ends the list");
            assertEquals(F + F + "a\n" + F + "b" + F + "\nafter", text(editor));
            var formats = ParagraphFormats.of(List.of(), spans(editor));
            assertEquals(ParagraphFormats.LIST_INDENT, formats.get(0).left());
            assertEquals(-ParagraphFormats.ITEM_BOX, formats.get(0).firstLine(), "the label hangs");
            assertEquals(0, formats.get(2).left(), "after the list");
        });
    }

    @Test void theoremsRunOverParagraphsUntilTheirEnd() throws Exception {
        onEditor(EMPTY, 1.0, editor -> {
            type(editor, "\\begin{theorem}First part.\nSecond part.\n\\end{theorem}Plain.");
            var s = spans(editor);
            assertEquals(List.of("theorem=1", "end=theorem"), kinds(s));
            String plain = text(editor);
            var second = editor.getStyledDocument().getCharacterElement(plain.indexOf("Second")).getAttributes();
            assertTrue(StyleConstants.isItalic(second), "still the theorem after Enter");
            var after = editor.getStyledDocument().getCharacterElement(plain.indexOf("Plain")).getAttributes();
            assertFalse(StyleConstants.isItalic(after), "upright once it ended");
            assertEquals(Structure.THEOREM, openAfter(s, plain.indexOf("Second")));
            assertNull(openAfter(s, plain.indexOf("Plain")));
        });
    }

    private static Structure openAfter(List<PdfDocument.NoteSpan> spans, int offset) {
        var open = StructureNumbering.openEnvironments(NoteSpans.slice(spans, 0, offset));
        return open.isEmpty() ? null : open.get(0);
    }

    @Test void endIsOfferedOnlyInsideAnEnvironmentAndClosesTheInnermost() throws Exception {
        onEditor(EMPTY, 1.0, editor -> {
            assertNull(editor.openEnvironment());
            type(editor, "\\end x");
            assertEquals(List.of(), kinds(spans(editor)), "nothing to end: the text stays text");
            editor.setText("");
            type(editor, "\\begin{quote}\\begin{center}hi");
            assertEquals(Structure.CENTER, editor.openEnvironment());
            editor.insertStructure(Structure.END);
            assertEquals(Structure.QUOTE, editor.openEnvironment());
            editor.insertStructure(Structure.END);
            assertNull(editor.openEnvironment());
        });
    }

    @Test void theTitleBlockIsCentredAndTheDateIsToday() throws Exception {
        onEditor(EMPTY, 1.0, editor -> {
            editor.insertStructure(Structure.DATE);
            String plain = text(editor);
            assertTrue(plain.matches(F + "[A-Z][a-z]+ \\d{1,2}, \\d{4}"), plain);
            assertEquals(ParagraphFormats.Align.CENTER, ParagraphFormats.of(List.of(), spans(editor)).get(0).align());
        });
    }

    @Test void theContentsInTheEditorListTheHeadingsOfEveryPage() throws Exception {
        String times = "Times New Roman";
        var earlier = List.of(PdfDocument.NoteSpan.label(Structure.SECTION, true, false, 17, times),
                new PdfDocument.NoteSpan("Earlier\n", true, false, false, 17, times));
        var later = List.of(PdfDocument.NoteSpan.label(Structure.SECTION, true, false, 17, times),
                new PdfDocument.NoteSpan("Later", true, false, false, 17, times));
        onEditor(EMPTY, 1.0, editor -> {
            editor.setSurroundings(List.of(earlier), List.of(later));
            editor.insertStructure(Structure.CONTENTS);
            type(editor, "\\section Here\n");
            var contents = (ContentsBlock) StyleConstants.getIcon(editor.getStyledDocument().getCharacterElement(0).getAttributes());
            var entries = contents.entries();
            assertEquals(List.of("1 Earlier p1", "2 Here p2", "3 Later p3"), entries.stream()
                    .map(e -> e.number() + " " + e.title() + " p" + e.page()).toList());
        });
    }

    @Test void anEnvironmentRunningAcrossPagesKeepsItsLookOnTheNextPage() {
        var item = PdfDocument.NoteSpan.label(Structure.ITEM, false, false, 12, "Times New Roman");
        var page1 = List.of(PdfDocument.NoteSpan.label(Structure.ITEMIZE, false, false, 12, "Times New Roman"), item,
                new PdfDocument.NoteSpan("one\n", false, false, false, 12));
        var page2 = List.of(item, new PdfDocument.NoteSpan("two", false, false, false, 12));
        float alone = PdfWrapTextLayout.page(page2, 0, List.of()).lines().get(0).segments().get(1).x();
        float continued = PdfWrapTextLayout.page(page1, page2, 0, List.of()).lines().get(0).segments().get(1).x();
        assertEquals(alone + ParagraphFormats.LIST_INDENT, continued, 0.01, "still indented as an item of the list");
    }

    @Test void savedFilesKeepEveryKindAndLatexSeesItsEnvironments() throws Exception {
        String times = "Times New Roman";
        List<PdfDocument.NoteSpan> story = new ArrayList<>();
        for (Structure kind : Structure.values()) {
            if (kind.isMath()) story.add(PdfDocument.NoteSpan.display("x=1", kind, 12, times));
            else if (kind.isTable()) story.add(PdfDocument.NoteSpan.block(kind, "{lc}a & b", 12, times));
            else if (kind.isPicture()) story.add(PdfDocument.NoteSpan.block(kind,
                    TablesFiguresColumnsEditingTest.picture(4, 3).encode(), 12, times));
            else story.add(PdfDocument.NoteSpan.label(kind, false, false, 12, times));
            story.add(new PdfDocument.NoteSpan("t\n", false, false, false, 12));
        }
        var numbered = StructureNumbering.number(List.of(), story);
        String tex = pdf_editor.data_access.TexCodecAccess.spans(numbered);
        assertTrue(tex.contains("\\mlx{Times New Roman}{12}{}{end}{"), "an end names what it closes for LaTeX");
        var back = pdf_editor.data_access.TexCodecAccess.parseSpans(tex);
        assertEquals(story.size(), back.size());
        for (int i = 0; i < story.size(); i++) {
            assertEquals(story.get(i).structure(), back.get(i).structure(), "span " + i);
            assertEquals(story.get(i).math(), back.get(i).math(), "the source of span " + i);
        }
        assertNotNull(InlineObjects.of(back.get(0)));
    }

    @Test void theRibbonNoLongerMakesTextBoxes() {
        var editor = new pdf_editor.use_case.DocumentEditor();
        var controller = new pdf_editor.adapter.PdfEditorController(new pdf_editor.use_case.MaterialStore(), editor,
                new pdf_editor.use_case.AutoLayoutInteractor(editor),
                new pdf_editor.use_case.PdfExportInteractor((d, f) -> { }, (d, dpi) -> List.of()), PdfWrapTextLayout::reflow);
        var panel = new view.board.doc.DocEditorPanel(controller);
        try {
            List<String> names = new ArrayList<>();
            collectNames(panel, names);
            assertFalse(names.contains("ribbon.Text box"), "no Text box button");
            assertFalse(names.contains("ribbon.Edit note"), "no Edit note button");
        } finally { panel.close(); }
    }

    // ribbons other than the shown one aren't in the component tree: walk every tab
    private static void collectNames(java.awt.Container panel, List<String> names) {
        for (var tab : List.of("Home", "Insert", "Layout", "View")) {
            for (var button : find(panel, javax.swing.JToggleButton.class)) if (tab.equals(button.getText())) button.doClick();
            for (var c : find(panel, java.awt.Component.class)) if (c.getName() != null) names.add(c.getName());
        }
    }

    private static <T> List<T> find(java.awt.Container root, Class<T> type) {
        List<T> out = new ArrayList<>();
        for (var c : root.getComponents()) {
            if (type.isInstance(c)) out.add(type.cast(c));
            if (c instanceof java.awt.Container k) out.addAll(find(k, type));
        }
        return out;
    }
}
