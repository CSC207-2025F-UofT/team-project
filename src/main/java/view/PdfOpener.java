package view;

import java.io.IOException;

/** Opens a PDF for the student to read, normally in the computer's own PDF viewer. */
public interface PdfOpener {

  /**
   * Opens the PDF.
   *
   * @param pdf the PDF's bytes
   * @return false when this computer cannot open PDFs at all
   * @throws IOException if the PDF could not be written or opened
   */
  boolean open(byte[] pdf) throws IOException;
}
