package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.util.List;
import java.util.function.Consumer;
import entity.PdfDocument;

/** Dashboard that lists previously saved documents. */
public final class DashboardPanel extends JPanel {
  private static final long serialVersionUID = 1L;
  private static final int LIST_WIDTH = 400;
  private static final int LIST_HEIGHT = 300;
  private static final int DASHBOARD_PADDING = 12;
  private static final int HEADING_TOP_PADDING = 4;
  private static final int HEADING_SIDE_PADDING = 4;
  private static final int HEADING_BOTTOM_PADDING = 12;
  private final DefaultListModel<PdfDocument> documents = new DefaultListModel<>();
  private final JList<PdfDocument> documentList;

  /**
   * Builds the dashboard.
   *
   * @param onImport callback run when the user asks to import a PDF
   * @param savedDocuments documents saved in earlier sessions
   * @param onOpenSelected callback run when the user picks a listed document
   */
  public DashboardPanel(
      final List<PdfDocument> savedDocuments,
      final Runnable onImport,
      final Consumer<PdfDocument> onOpenSelected) {
    setLayout(new BorderLayout());
    setBackground(UiStyle.APP_BACKGROUND);
    setBorder(
      BorderFactory.createEmptyBorder(
        DASHBOARD_PADDING, DASHBOARD_PADDING, DASHBOARD_PADDING, DASHBOARD_PADDING));

    final JLabel heading = new JLabel("Saved documents");
    heading.setForeground(UiStyle.TEXT);
    heading.setBorder(
      BorderFactory.createEmptyBorder(
        HEADING_TOP_PADDING,
        HEADING_SIDE_PADDING,
        HEADING_BOTTOM_PADDING,
        HEADING_SIDE_PADDING));
    add(heading, BorderLayout.NORTH);

    for (PdfDocument document : savedDocuments) {
      documents.addElement(document);
    }
    documentList = new JList<>(documents);
    documentList.setCellRenderer(
        new DefaultListCellRenderer() {
          private static final long serialVersionUID = 1L;

          @Override
          public Component getListCellRendererComponent(
              final JList<?> list,
              final Object value,
              final int index,
              final boolean isSelected,
              final boolean cellHasFocus) {
            final JLabel label =
                (JLabel)
                    super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
            final PdfDocument document = (PdfDocument) value;
            label.setText(document.getTitle());
            label.setToolTipText(document.getFilePath());
            return label;
          }
        });
    final JScrollPane scrollPane = new JScrollPane(documentList);
    scrollPane.getViewport().setBackground(UiStyle.SURFACE);
    scrollPane.setBorder(BorderFactory.createLineBorder(UiStyle.BORDER));
    scrollPane.setPreferredSize(new Dimension(LIST_WIDTH, LIST_HEIGHT));
    add(scrollPane, BorderLayout.CENTER);
    documentList.addListSelectionListener(
        event -> {
          if (!event.getValueIsAdjusting()) {
            final PdfDocument selected = documentList.getSelectedValue();
            if (selected != null) {
              onOpenSelected.accept(selected);
            }
          }
        });

    final JPanel actions = new JPanel();
    actions.setBackground(UiStyle.APP_BACKGROUND);
    final JButton importButton = new JButton("Import PDF");
    UiStyle.styleButton(importButton);
    importButton.addActionListener(event -> onImport.run());
    actions.add(importButton);
    add(actions, BorderLayout.SOUTH);
  }

  /** Adds a newly imported document or refreshes an existing entry. */
  public void addOrUpdateDocument(final PdfDocument document) {
    for (int index = 0; index < documents.size(); index++) {
      if (documents.get(index).getId().equals(document.getId())) {
        documents.set(index, document);
        return;
      }
    }
    documents.add(0, document);
  }

  /** Clears the current row so it can be selected and opened again. */
  public void clearSelection() {
    documentList.clearSelection();
  }
}
