package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.BorderFactory;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;

/**
 * Holds the PDF rendering surface and the transparent annotation overlay. The overlay
 * sits in a higher layer so mouse clicks are captured for placing notes while the
 * placeholder PDF panel remains visible underneath.
 */
public final class ViewerPanel extends JPanel {
  private static final long serialVersionUID = 1L;

  /** Placeholder rendering surface that a future PDFBox adapter will draw into. */
  private final PdfPanel pdfPanel = new PdfPanel();
  /** Overlay that captures click positions and renders annotation markers. */
  private final AnnotationOverlayPanel overlay = new AnnotationOverlayPanel();
  /** Layered pane keeping the overlay above the rendering surface. */
  private final JLayeredPane layeredPane = new JLayeredPane();

  /** Creates the viewer panel. */
  public ViewerPanel() {
    super(new BorderLayout());
    final TitledBorder border =
        BorderFactory.createTitledBorder("PDF viewer (rendering boundary)");
    setBorder(border);

    layeredPane.add(pdfPanel, JLayeredPane.DEFAULT_LAYER);
    layeredPane.add(overlay, JLayeredPane.PALETTE_LAYER);
    add(layeredPane, BorderLayout.CENTER);

    layeredPane.addComponentListener(
        new ComponentAdapter() {
          @Override
          public void componentResized(final ComponentEvent event) {
            syncLayerBounds();
          }
        });
  }

  /** @return the embedded placeholder PDF panel */
  public PdfPanel getPdfPanel() {
    return pdfPanel;
  }

  /** @return the annotation overlay */
  public AnnotationOverlayPanel getOverlay() {
    return overlay;
  }

  private void syncLayerBounds() {
    final Dimension size = layeredPane.getSize();
    pdfPanel.setBounds(0, 0, size.width, size.height);
    overlay.setBounds(0, 0, size.width, size.height);
  }
}
