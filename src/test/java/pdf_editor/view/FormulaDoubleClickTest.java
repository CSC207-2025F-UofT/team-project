package pdf_editor.view;

import org.junit.jupiter.api.Test;
import pdf_editor.adapter.PdfEditorController;
import pdf_editor.domain.PdfDocument;
import pdf_editor.rendering.InlineFormula;
import pdf_editor.rendering.PdfWrapTextLayout;
import pdf_editor.use_case.AutoLayoutInteractor;
import pdf_editor.use_case.DocumentEditor;
import pdf_editor.use_case.MaterialStore;
import pdf_editor.use_case.PdfExportInteractor;
import view.board.doc.DocEditorPanel;

import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Double-clicking a formula in the page text opens it for editing, whether or not the text was already open. */
@org.junit.jupiter.api.Timeout(60)
class FormulaDoubleClickTest {
    private static final List<PdfDocument.NoteSpan> BODY = List.of(
            new PdfDocument.NoteSpan("Area ", false, false, false, 16),
            PdfDocument.NoteSpan.formula("\\pi r^2", 16, "Times New Roman"),
            new PdfDocument.NoteSpan(" of a circle.", false, false, false, 16));

    private static PdfEditorController controller() {
        DocumentEditor editor = new DocumentEditor();
        PdfEditorController controller = new PdfEditorController(new MaterialStore(), editor,
                new AutoLayoutInteractor(editor), new PdfExportInteractor((d, f) -> { }, (d, dpi) -> List.of()),
                PdfWrapTextLayout::reflow);
        controller.updateFlowingBody(0, List.of(BODY));
        return controller;
    }

    // centre of the formula on screen (zoom 1: screen = page margin + page point)
    private static Point formulaOnScreen() {
        for (var line : PdfWrapTextLayout.page(BODY, 0, List.of()).lines())
            for (var segment : line.segments())
                if (segment.style().isFormula()) {
                    InlineFormula f = InlineFormula.of(segment.style().math(), segment.style().size());
                    float x = segment.x() + f.getIconWidth() / 2f;
                    float y = segment.baseline() - f.ascent() + f.getIconHeight() / 2f;
                    return new Point(PdfPageCanvas.PAGE_MARGIN + Math.round(x), PdfPageCanvas.PAGE_MARGIN + Math.round(y));
                }
        throw new AssertionError("no formula laid out");
    }

    private static void click(Component target, Point p, int count) {
        for (int id : new int[] {MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED, MouseEvent.MOUSE_CLICKED})
            target.dispatchEvent(new MouseEvent(target, id, System.currentTimeMillis(),
                    id == MouseEvent.MOUSE_RELEASED || id == MouseEvent.MOUSE_CLICKED ? 0 : MouseEvent.BUTTON1_DOWN_MASK,
                    p.x, p.y, count, false, MouseEvent.BUTTON1));
    }

    private static List<String> formulas(PdfEditorController controller) {
        return controller.body().stream().filter(PdfDocument.NoteSpan::isFormula).map(PdfDocument.NoteSpan::math).toList();
    }

    @Test void doubleClickOnTheClosedPageEditsTheFormula() throws Exception {
        PdfEditorController controller = controller();
        String[] asked = new String[1];
        SwingUtilities.invokeAndWait(() -> {
            DocEditorPanel panel = new DocEditorPanel(controller);
            try {
                PdfPageCanvas page = panel.pageView();
                page.setSize(700, 950);
                page.setFormulaPrompt(current -> { asked[0] = current; return "y^3"; });
                Point at = formulaOnScreen();
                click(page, at, 1);
                click(page, at, 2);
                page.finishInlineEdit();
            } finally { panel.close(); }
        });
        assertEquals("\\pi r^2", asked[0], "the dialog starts from the formula's LaTeX");
        assertEquals(List.of("y^3"), formulas(controller));
    }

    @Test void doubleClickInsideTheOpenTextEditsTheFormulaAndEmptyRemovesIt() throws Exception {
        PdfEditorController controller = controller();
        SwingUtilities.invokeAndWait(() -> {
            DocEditorPanel panel = new DocEditorPanel(controller);
            try {
                PdfPageCanvas page = panel.pageView();
                page.setSize(700, 950);
                page.setFormulaPrompt(current -> "");
                Point at = formulaOnScreen();
                click(page, at, 1);   // opens the text
                InlineNoteEditor editor = null;
                for (Component c : page.getComponents()) if (c instanceof InlineNoteEditor e) editor = e;
                assertNotNull(editor, "the text is open for typing");
                click(editor, SwingUtilities.convertPoint(page, at, editor), 2);
                page.finishInlineEdit();
            } finally { panel.close(); }
        });
        assertTrue(formulas(controller).isEmpty(), "an empty answer removes the formula");
        assertTrue(pdf_editor.domain.NoteSpans.plainText(controller.body()).contains("of a circle."));
    }
}
