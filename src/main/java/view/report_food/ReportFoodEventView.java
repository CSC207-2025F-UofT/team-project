package view.report_food;

import entity.ReportReason;
import interface_adapter.report_food.ReportFoodEventController;
import interface_adapter.report_food.ReportFoodEventViewModel;
import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;


/**
 * View for reporting a food event.
 */
public class ReportFoodEventView {

  private final ReportFoodEventController controller;
  private final ReportFoodEventViewModel viewModel;

  public ReportFoodEventView(
      ReportFoodEventController controller,
      ReportFoodEventViewModel viewModel) {

    this.controller = controller;
    this.viewModel = viewModel;
  }

  public void showReportDialog(
      Component parent, String eventId) {

    String[] reasons = {
        "Incorrect food information",
        "No longer available",
        "Other"
    };

    JComboBox<String> reasonBox =
        new JComboBox<>(reasons);

    JTextField customReasonField = new JTextField();
    customReasonField.setEnabled(false);

    reasonBox.addActionListener(event ->
        customReasonField.setEnabled(
            reasonBox.getSelectedIndex() == 2
        )
    );

    JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

    panel.add(new JLabel("Select a report reason:"));
    panel.add(reasonBox);
    panel.add(new JLabel("Custom reason (Other only):"));
    panel.add(customReasonField);

    int result = JOptionPane.showConfirmDialog(
        parent,
        panel,
        "Report Food Alert",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );

    if (result != JOptionPane.OK_OPTION) {
      return;
    }

    ReportReason reason;

    switch (reasonBox.getSelectedIndex()) {
      case 0:
        reason = ReportReason.INCORRECT_FOOD_INFORMATION;
        break;
      case 1:
        reason = ReportReason.NO_LONGER_AVAILABLE;
        break;
      default:
        reason = ReportReason.OTHER;
    }

    String customReason = reason == ReportReason.OTHER
        ? customReasonField.getText().trim()
        : null;

    controller.execute(eventId, reason, customReason);

    JOptionPane.showMessageDialog(
        parent,
        viewModel.getMessage(),
        viewModel.isSuccess() ? "Success" : "Report Failed",
        viewModel.isSuccess()
            ? JOptionPane.INFORMATION_MESSAGE
            : JOptionPane.ERROR_MESSAGE
    );
  }
}