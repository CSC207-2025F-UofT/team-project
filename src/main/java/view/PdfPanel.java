package view;

import java.awt.Color;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Placeholder panel for a PDF renderer such as Apache PDFBox. */
public final class PdfPanel extends JPanel {
  private static final long serialVersionUID = 1L;
  /** Current one-based page displayed by this placeholder panel. */
  private int page = 1;

  /** Creates a panel that prompts the user to import a PDF. */
  public PdfPanel() {
    setBackground(Color.LIGHT_GRAY);
    add(new JLabel("Import a PDF to begin (PDF renderer boundary)"));
  }

  /** @return the currently displayed page */
  public int getPage() {
    return page;
  }

  /**
   * Sets the currently displayed page.
   *
   * @param pageNumber the one-based page number
   */
  public void setPage(final int pageNumber) {
    if (pageNumber < 1) {
      throw new IllegalArgumentException("page must be positive");
    }
    this.page = pageNumber;
  }
}
