package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

/**
 * Shows a resume the way it will print: each PDF page is drawn as a white sheet, scaled to the
 * panel's width, one below the other. Before there is a PDF it shows a short message instead.
 */
public class ResumePreviewPanel extends JPanel {

  private static final String MESSAGE_CARD = "message";
  private static final String PAGES_CARD = "pages";
  private static final float RENDER_SCALE = 1.25f;

  private final CardLayout cards = new CardLayout();
  private final JTextArea message = new JTextArea();
  private final PagesPanel pages = new PagesPanel();
  private final JScrollPane pagesScroll = new JScrollPane(pages);

  /**
   * Constructs the panel.
   *
   * @param placeholder text shown before any PDF is set
   */
  public ResumePreviewPanel(String placeholder) {
    setLayout(cards);
    setPreferredSize(new Dimension(380, 500));
    setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

    message.setEditable(false);
    message.setLineWrap(true);
    message.setWrapStyleWord(true);
    message.setForeground(new Color(110, 110, 110));
    message.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
    message.setText(placeholder);
    JPanel messagePanel = new JPanel(new BorderLayout());
    messagePanel.setBackground(Color.WHITE);
    message.setBackground(Color.WHITE);
    messagePanel.add(message, BorderLayout.CENTER);

    pagesScroll.setBorder(BorderFactory.createEmptyBorder());
    pagesScroll.getViewport().setBackground(new Color(236, 238, 241));
    pagesScroll.getVerticalScrollBar().setUnitIncrement(16);

    add(messagePanel, MESSAGE_CARD);
    add(pagesScroll, PAGES_CARD);
    cards.show(this, MESSAGE_CARD);
    getAccessibleContext().setAccessibleName("Resume preview");
  }

  /**
   * Shows a message instead of a PDF.
   *
   * @param text the message to show
   */
  public void setPreviewText(String text) {
    message.setText(text);
    message.setCaretPosition(0);
    pages.setImages(List.of());
    cards.show(this, MESSAGE_CARD);
  }

  /**
   * Draws every page of the PDF. If the bytes cannot be read as a PDF, a message says so.
   *
   * @param pdf the PDF to show
   */
  public void showPdf(byte[] pdf) {
    if (pdf == null || pdf.length == 0) {
      setPreviewText("No resume to preview.");
      return;
    }
    List<BufferedImage> images = new ArrayList<>();
    try (PDDocument document = PDDocument.load(pdf)) {
      PDFRenderer renderer = new PDFRenderer(document);
      for (int index = 0; index < document.getNumberOfPages(); index++) {
        images.add(renderer.renderImage(index, RENDER_SCALE));
      }
    } catch (IOException | RuntimeException exception) {
      setPreviewText("A preview is not available for this file. Use View PDF to open it.");
      return;
    }
    pages.setImages(images);
    cards.show(this, PAGES_CARD);
    pagesScroll.getVerticalScrollBar().setValue(0);
  }

  /** Returns how many PDF pages are showing, or zero while a message is showing. */
  public int getPageCount() {
    return pages.images.size();
  }

  /** Returns the message currently shown in place of a PDF. */
  public String getPreviewText() {
    return message.getText();
  }

  /** Paints page images stacked vertically, each scaled to fit the visible width. */
  private static final class PagesPanel extends JPanel implements Scrollable {
    private static final int GAP = 12;
    private List<BufferedImage> images = List.of();

    PagesPanel() {
      setOpaque(false);
    }

    void setImages(List<BufferedImage> images) {
      this.images = List.copyOf(images);
      revalidate();
      repaint();
    }

    private int pageWidth() {
      int available = getParent() == null ? getWidth() : getParent().getWidth();
      return Math.max(120, available - 2 * GAP);
    }

    private int pageHeight(BufferedImage image) {
      return Math.round(image.getHeight() * (pageWidth() / (float) image.getWidth()));
    }

    @Override
    public Dimension getPreferredSize() {
      int height = GAP;
      for (BufferedImage image : images) {
        height += pageHeight(image) + GAP;
      }
      return new Dimension(pageWidth() + 2 * GAP, height);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
      super.paintComponent(graphics);
      Graphics2D canvas = (Graphics2D) graphics.create();
      canvas.setRenderingHint(
          RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      canvas.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
      int top = GAP;
      int width = pageWidth();
      for (BufferedImage image : images) {
        int height = pageHeight(image);
        canvas.setColor(new Color(0, 0, 0, 40));
        canvas.fillRect(GAP + 2, top + 2, width, height);
        canvas.drawImage(image, GAP, top, width, height, null);
        canvas.setColor(new Color(210, 210, 210));
        canvas.drawRect(GAP, top, width - 1, height - 1);
        top += height + GAP;
      }
      canvas.dispose();
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
      return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
      return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
      return orientation == SwingConstants.VERTICAL ? visible.height : visible.width;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
      return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
      return false;
    }
  }
}
