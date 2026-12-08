package use_case.explain_note;

import entity.TextGlyph;
import java.io.IOException;
import java.util.List;

/** Extracts the text of a PDF page to give an explanation context. */
public interface ExplainNoteDataAccessInterface {
  /**
   * Returns the glyphs of a page in reading order, including inferred spaces and breaks.
   *
   * @param filePath the PDF file path
   * @param page one-based page number
   * @return the glyphs; empty if the page has no text layer (for example a scan)
   * @throws IOException if the PDF cannot be read
   */
  List<TextGlyph> getGlyphs(String filePath, int page) throws IOException;
}
