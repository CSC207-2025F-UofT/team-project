package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import interface_adapter.view_results.ViewResultsState;
import interface_adapter.view_results.ViewResultsViewModel;

/**
 * The screen showing the score and the question-by-question breakdown of an attempt.
 */
public class ViewResultsView extends JPanel implements PropertyChangeListener {
  private static final String[] COLUMNS = {"Question", "Your answer", "Correct answer", "Result"};

  private final String viewName = ViewResultsViewModel.VIEW_NAME;

  private final JLabel nameLabel = new JLabel();
  private final JLabel scoreLabel = new JLabel();
  private final JLabel errorLabel = new JLabel();
  private final JButton doneButton = new JButton("Done");
  private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
    @Override
    public boolean isCellEditable(int row, int column) {
      return false;
    }
  };

  /** What the Done button does. Set when the app is wired together. */
  private Runnable doneAction = () -> { };

  public ViewResultsView(ViewResultsViewModel viewResultsViewModel) {
    viewResultsViewModel.addPropertyChangeListener(this);

    final JPanel header = new JPanel();
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
    header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    errorLabel.setForeground(Color.RED);
    header.add(nameLabel);
    header.add(scoreLabel);
    header.add(errorLabel);

    final JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    bottom.add(doneButton);
    doneButton.addActionListener(evt -> doneAction.run());

    setLayout(new BorderLayout());
    add(header, BorderLayout.NORTH);
    add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);
    add(bottom, BorderLayout.SOUTH);

    showState(viewResultsViewModel.getState());
  }

  public String getViewName() {
    return viewName;
  }

  public void setDoneAction(Runnable doneAction) {
    this.doneAction = doneAction;
  }

  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    showState((ViewResultsState) evt.getNewValue());
  }

  private void showState(ViewResultsState state) {
    nameLabel.setText(state.getQuizName());
    scoreLabel.setText(state.getScoreText());
    errorLabel.setText(state.getErrorMessage());

    tableModel.setRowCount(0);
    for (String[] row : state.getRows()) {
      tableModel.addRow(row);
    }
  }
}