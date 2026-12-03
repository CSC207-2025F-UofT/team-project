package view;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;

/** Holds the PDF rendering area; currently wraps the placeholder {@link PdfPanel}. */
public final class ViewerPanel extends JPanel {
  private static final long serialVersionUID = 1L;
  private final PdfPanel pdfPanel = new PdfPanel();

  /** Creates the viewer panel. */
  public ViewerPanel() {
    setLayout(new BorderLayout());
    final TitledBorder border =
        BorderFactory.createTitledBorder("PDF viewer (rendering boundary)");
    setBorder(border);
    add(pdfPanel, BorderLayout.CENTER);
  }

  /** @return the embedded placeholder PDF panel */
  public PdfPanel getPdfPanel() {
    return pdfPanel;
  }
}
