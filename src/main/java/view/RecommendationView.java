package view;

import interface_adapter.recommendation.RecommendationController;
import interface_adapter.recommendation.RecommendationRow;
import interface_adapter.recommendation.RecommendationViewModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Ranked internships with their matched skills and a copyable link for the selected row. */
public final class RecommendationView extends JPanel {
  private final DefaultTableModel rows =
      new DefaultTableModel(
          new String[] {"Position", "Company", "Location", "Catalog skill match"},
          0) {
        @Override
        public boolean isCellEditable(int row, int column) {
          return false;
        }
      };
  private final JTable table = new JTable(rows);
  private final JScrollPane results = new JScrollPane(table);
  private final JLabel source = new JLabel();
  private final JLabel status = new JLabel();
  private final JLabel warning = new JLabel();
  private final JTextArea comparison = new JTextArea(8, 40);
  private final JTextField url = new JTextField();
  private final JButton open = new JButton("Open application page");
  private final JButton refresh = new JButton("Refresh job postings");
  private final JButton saveToShortlist = new JButton("Save to Shortlist");
  private final Consumer<String> onSaveToShortlist;
  private List<RecommendationRow> displayed = List.of();

  /** Builds the Recommendations page with an optional shortlist action. */
  public RecommendationView(
      RecommendationController controller,
      RecommendationViewModel model,
      LinkOpener links,
      String sourceLabel,
      Runnable editProfile,
      Consumer<String> onSaveToShortlist) {
    super(new BorderLayout(8, 8));
    this.onSaveToShortlist = onSaveToShortlist;
    setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    JPanel header = new JPanel();
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
    source.setText(sourceLabel);
    header.add(source);
    status.setToolTipText(sourceLabel);
    header.add(status);
    JLabel ranking = new JLabel("Ranked by skill coverage and number of matching skills.");
    ranking.setToolTipText(
        "Ranking divides matches by (detected skills + 1), so a single match"
            + " carries less weight. Custom matches affect ranking but are outside the catalog.");
    header.add(ranking);
    header.add(warning);
    add(header, BorderLayout.NORTH);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.setFillsViewportHeight(true);
    table.setRowHeight(30);
    table.getAccessibleContext().setAccessibleName("Recommended internships and matched skills");
    int[] widths = {330, 190, 200, 185};
    for (int column = 0; column < widths.length; column++) {
      table.getColumnModel().getColumn(column).setPreferredWidth(widths[column]);
    }
    table.setDefaultRenderer(
        Object.class,
        new DefaultTableCellRenderer() {
          @Override
          protected void setValue(Object value) {
            super.setValue(value);
            setToolTipText(getText());
          }
        });
    results.setColumnHeaderView(table.getTableHeader());
    add(results, BorderLayout.CENTER);
    url.setEditable(false);
    JLabel urlLabel = new JLabel("Application URL");
    urlLabel.setLabelFor(url);
    JPanel address = new JPanel(new BorderLayout(6, 0));
    address.add(urlLabel, BorderLayout.WEST);
    address.add(url, BorderLayout.CENTER);
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING, 4, 0));
    JButton edit = new JButton("Edit profile");
    actions.add(refresh);
    actions.add(edit);
    actions.add(open);
    if (onSaveToShortlist != null) {
      actions.add(saveToShortlist);
      saveToShortlist.addActionListener(
          event -> {
            int selected = table.getSelectedRow();
            if (selected < 0) {
              return;
            }

            int index = table.convertRowIndexToModel(selected);
            if (index >= 0 && index < displayed.size()) {
              String stableId = displayed.get(index).getStableId();
              if (stableId != null && !stableId.isBlank()) {
                onSaveToShortlist.accept(stableId);
              }
            }
          });
    }
    comparison.setEditable(false);
    comparison.setLineWrap(true);
    comparison.setWrapStyleWord(true);
    comparison.setFont(status.getFont());
    comparison.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
    comparison.getAccessibleContext().setAccessibleName("Internship details");
    JScrollPane details = new JScrollPane(comparison);
    details.setBorder(BorderFactory.createTitledBorder("Internship details"));
    JPanel footer = new JPanel(new BorderLayout(0, 6));
    footer.add(details, BorderLayout.NORTH);
    footer.add(address, BorderLayout.CENTER);
    footer.add(actions, BorderLayout.SOUTH);
    add(footer, BorderLayout.SOUTH);

    table.getSelectionModel().addListSelectionListener(event -> selectRow());
    open.addActionListener(
        event -> {
          try {
            links.open(url.getText());
          } catch (IOException | SecurityException exception) {
            status.setText("Could not open the browser. You can copy the application URL.");
          }
        });
    refresh.addActionListener(event -> controller.execute());
    edit.addActionListener(event -> editProfile.run());
    model.addPropertyChangeListener(event -> render(model.getState()));
    selectRow();
    render(model.getState());
  }

  private void render(RecommendationViewModel.State state) {
    if (!displayed.equals(state.getRows())) {
      replaceRows(state.getRows());
    }
    source.setVisible(!state.isLoading());
    status.setText(state.getMessage());
    warning.setText(state.getWarning());
    warning.setVisible(!state.getWarning().isEmpty());
    refresh.setEnabled(!state.isLoading());
  }

  private void replaceRows(List<RecommendationRow> next) {
    final int scroll = results.getVerticalScrollBar().getValue();
    int selected = table.getSelectedRow();
    final String selectedId =
        selected < 0 ? null : displayed.get(table.convertRowIndexToModel(selected)).getStableId();
    table.clearSelection();
    rows.setRowCount(0);
    displayed = next;
    for (RecommendationRow row : displayed) {
      rows.addRow(
          new Object[] {
            row.getTitle(),
            row.getCompany(),
            row.getLocation(),
            row.getCoverage()
          });
    }
    // Board updates can reorder the table. Keep the same posting selected by identity.
    if (selectedId != null) {
      for (int index = 0; index < displayed.size(); index++) {
        if (selectedId.equals(displayed.get(index).getStableId())) {
          int visible = table.convertRowIndexToView(index);
          if (visible >= 0) {
            table.setRowSelectionInterval(visible, visible);
          }
          break;
        }
      }
    }
    selectRow();
    results.getVerticalScrollBar().setValue(scroll);
  }

  private void selectRow() {
    int selected = table.getSelectedRow();
    int index = selected < 0 ? -1 : table.convertRowIndexToModel(selected);
    boolean valid = index >= 0 && index < displayed.size();

    if (valid) {
      RecommendationRow row = displayed.get(index);
      String gaps =
          row.getGaps().isEmpty()
              ? "No additional skills detected."
              : "Not listed in your profile: " + row.getGaps();
      comparison.setText(
          "Work arrangement: " + row.getArrangement()
              + "\nCatalog skill match: " + row.getCoverage()
              + "\nMatching profile keywords: " + row.getSkills()
              + "\n" + gaps
              + (row.getExcerpt().isEmpty() ? "" : "\nPosting excerpt: “" + row.getExcerpt() + "”")
              + "\n\nKeyword matches can miss requirements or include optional skills. "
              + "Check the original posting for details.");
    } else {
      comparison.setText(
          displayed.isEmpty() ? "" : "Select an internship to see details.");
    }
    comparison.setCaretPosition(0);
    url.setText(valid ? displayed.get(index).getUrl() : "");
    open.setEnabled(valid);

    boolean canSave =
        valid
            && onSaveToShortlist != null
            && displayed.get(index).getStableId() != null
            && !displayed.get(index).getStableId().isBlank();

    saveToShortlist.setEnabled(canSave);
  }
}
