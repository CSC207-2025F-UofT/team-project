package data_access;

import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import use_case.resume.import_resume.PdfValidator;

/** Opens the bytes with PDFBox to confirm they are a readable PDF with at least one page. */
public final class PdfBoxPdfValidator implements PdfValidator {

  @Override
  public boolean isReadable(byte[] pdf) {
    try (PDDocument document = PDDocument.load(pdf)) {
      return document.getNumberOfPages() > 0;
    } catch (IOException | RuntimeException exception) {
      return false;
    }
  }
}
