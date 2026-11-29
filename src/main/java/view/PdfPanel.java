package view;

import java.awt.Color;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Replace this panel's placeholder with a PDF renderer (for example Apache PDFBox). */
public final class PdfPanel extends JPanel {
  private int page = 1;

  /** Creates a panel that prompts the user to import a PDF. */
  public PdfPanel() {
    setBackground(Color.LIGHT_GRAY);
    add(new JLabel("Import a PDF to begin (PDF renderer boundary)"));
  }

  public int getPage() {
    return page;
  }

  /** Sets the currently displayed page. */
  public void setPage(int page) {
    if (page < 1) {
      throw new IllegalArgumentException("page must be positive");
    }
    this.page = page;
  }
}
