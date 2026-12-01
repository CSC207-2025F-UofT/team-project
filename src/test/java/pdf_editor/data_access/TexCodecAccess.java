package pdf_editor.data_access;

import pdf_editor.domain.PdfDocument;

import java.io.IOException;
import java.util.List;

/** Lets tests in other packages use the .tex codec's span encoding. */
public final class TexCodecAccess {
    private TexCodecAccess() { }

    public static String spans(List<PdfDocument.NoteSpan> spans) { return TexDocumentCodec.spans(spans); }

    public static List<PdfDocument.NoteSpan> parseSpans(String tex) throws IOException {
        return TexDocumentCodec.parseSpans(tex);
    }
}
