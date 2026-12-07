package view;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/** Writes the PDF to a temporary file and opens it in the default PDF viewer. */
public final class DesktopPdfOpener implements PdfOpener {

  @Override
  public boolean open(byte[] pdf) throws IOException {
    if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
      return false;
    }
    File pdfFile = File.createTempFile("resume-", ".pdf");
    pdfFile.deleteOnExit();
    Files.write(pdfFile.toPath(), pdf);
    Desktop.getDesktop().open(pdfFile);
    return true;
  }
}
