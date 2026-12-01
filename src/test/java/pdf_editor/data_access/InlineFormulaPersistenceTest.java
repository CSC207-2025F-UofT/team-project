package pdf_editor.data_access;

import org.junit.jupiter.api.Test;
import pdf_editor.domain.PdfDocument;
import pdf_editor.domain.SavedPdfDocument;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Inline formulas survive save/open; documents without them keep the old format older builds can read. */
class InlineFormulaPersistenceTest {
    private static final int MLP1 = 0x4d4c5031, MLP2 = 0x4d4c5032;

    private static byte[] save(PdfDocument document) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new PdfDocumentCodec().write(new DataOutputStream(bytes),
                new SavedPdfDocument(UUID.randomUUID(), "Notes", Instant.EPOCH, document, 0, 1.0), null);
        return bytes.toByteArray();
    }

    private static PdfDocument open(byte[] bytes) throws Exception {
        return new PdfDocumentCodec().read(new DataInputStream(new ByteArrayInputStream(bytes))).document();
    }

    private static int magic(byte[] bytes) throws Exception {
        return new DataInputStream(new ByteArrayInputStream(bytes)).readInt();
    }

    @Test void formulasInBodyAndTextBoxesRoundTrip() throws Exception {
        PdfDocument document = new PdfDocument();
        List<PdfDocument.NoteSpan> body = List.of(
                new PdfDocument.NoteSpan("Area ", false, false, false, 12),
                PdfDocument.NoteSpan.formula("\\pi r^2", 12, "Times New Roman"),
                new PdfDocument.NoteSpan(" done", true, false, false, 12));
        document.setBody(0, body);
        document.add(0, PdfDocument.Placement.note("", 80, 400, 200, 60)
                .withSpans(List.of(PdfDocument.NoteSpan.formula("\\frac{1}{2}", 14, "Arial"))));
        byte[] bytes = save(document);
        assertEquals(MLP2, magic(bytes));
        PdfDocument reopened = open(bytes);
        assertEquals(body, reopened.body(0));
        assertEquals("\\frac{1}{2}", reopened.placements(0).get(0).noteSpans().get(0).math());
    }

    @Test void documentsWithoutFormulasStayInTheOriginalFormat() throws Exception {
        PdfDocument document = new PdfDocument();
        document.setBody(0, List.of(new PdfDocument.NoteSpan("plain", false, true, false, 12)));
        byte[] bytes = save(document);
        assertEquals(MLP1, magic(bytes), "older builds can still open it");
        assertEquals(document.body(0), open(bytes).body(0));
    }
}
