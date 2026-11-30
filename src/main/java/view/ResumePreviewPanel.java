package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/**
 * A white, portrait-shaped "sheet of paper" used to preview a resume.
 * Shows plain text for now; can later be swapped for a rendered PDF page.
 */
public class ResumePreviewPanel extends JPanel {

  private final JTextArea textArea = new JTextArea();

  /**
   * Constructs the panel.
   *
   * @param placeholder text shown before any real content is set
   */
  public ResumePreviewPanel(String placeholder) {
    super(new BorderLayout());

    setPreferredSize(new Dimension(320, 420));
    setBackground(Color.WHITE);
    setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Color.GRAY),
        BorderFactory.createEmptyBorder(16, 16, 16, 16)));

    textArea.setEditable(false);
    textArea.setLineWrap(true);
    textArea.setWrapStyleWord(true);
    textArea.setOpaque(false);
    textArea.setText(placeholder);

    add(textArea, BorderLayout.CENTER);
    getAccessibleContext().setAccessibleName("Resume preview");
  }

  /**
   * Replaces the preview's text and scrolls back to the top.
   *
   * @param text the new preview text
   */
  public void setPreviewText(String text) {
    textArea.setText(text);
    textArea.setCaretPosition(0);
  }
}