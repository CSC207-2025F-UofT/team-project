package pdf_editor.view;

import org.junit.jupiter.api.Test;
import pdf_editor.domain.PdfDocument;
import pdf_editor.use_case.DocumentEditor;
import pdf_editor.rendering.NoteTextDocumentFactory;
import javax.swing.text.StyleConstants;
import java.awt.event.MouseEvent;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class WordTextBoxRegressionTest {
    private PdfDocument.Placement note(){return new DocumentEditor().addNote(0,"Hello",20,30);}
    @Test void zoomHalfScalesEditorFontNotPersistedFontSize() throws Exception {
        // The editor keeps the text at its real size (laid out exactly like the page) and draws it at the zoom.
        var half = new InlineNoteEditor(note(),0.5,s-> {}, ()-> {});
        var full = new InlineNoteEditor(note(),1.0,s-> {}, ()-> {});
        assertEquals(16,StyleConstants.getFontSize(half.getStyledDocument().getCharacterElement(0).getAttributes()));
        half.setSize(100, 40); full.setSize(200, 80);
        int end = "Hello".length();
        double halfWidth = half.modelToView2D(end).getX() - half.modelToView2D(0).getX();
        double fullWidth = full.modelToView2D(end).getX() - full.modelToView2D(0).getX();
        assertEquals(fullWidth / 2, halfWidth, 0.5, "drawn at half size");
    }
    @Test void savingZoomedTextRestoresLogicalFontSize() {
        final List<PdfDocument.NoteSpan>[] result=new List[]{null};
        var pane = new InlineNoteEditor(note(),0.5,s->result[0]=s,()->{});
        pane.finish();
        assertEquals(16,result[0].get(0).size());
    }
    @Test void editingAtDoubleZoomStoresOriginalTextSize() {
        final List<PdfDocument.NoteSpan>[] result=new List[]{null};
        var pane = new InlineNoteEditor(note(),2,s->result[0]=s,()->{});
        pane.finish();assertEquals(16,result[0].get(0).size());
    }
    @Test void rendererAndEditorShareMatchingTextMargins() {
        var pane = NoteTextDocumentFactory.createPane(note());
        assertEquals(6,pane.getMargin().top);
        assertEquals(7,pane.getMargin().left);
    }
    @Test void finishCannotDuplicateSavedParagraphs() {
        int[] commits={0};
        var pane = new InlineNoteEditor(note(),1,s->commits[0]++,()->{});
        pane.setText("PPT style");pane.finish();pane.finish();
        assertEquals(1,commits[0]);
    }
    @Test void formattingAtZoomPreservesLogicalSize() {
        final List<PdfDocument.NoteSpan>[] result=new List[]{null};
        var pane = new InlineNoteEditor(note(),2,s->result[0]=s,()->{});
        pane.select(0,pane.getText().length());pane.fontSize(24);pane.finish();
        assertEquals(24,result[0].get(0).size());
    }
}
