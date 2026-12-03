package view;

import interface_adapter.export_journal.ExportJournalController;
import interface_adapter.export_journal.ExportJournalState;
import interface_adapter.export_journal.ExportJournalViewModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.util.Locale;

/**
 * An Export button that saves the current trip's journal as an HTML page, plus a line showing the result.
 */
public class ExportJournalView extends JPanel implements PropertyChangeListener {
    private static final Color ERROR_COLOR = new Color(176, 0, 32);
    private static final Color STATUS_COLOR = new Color(0, 110, 50);

    private final ExportJournalViewModel viewModel;
    private final ExportJournalController controller;

    private final JButton exportButton = new JButton("Export journal…");
    private final JLabel messageLabel = new JLabel(" ");

    /**
     * Creates the view.
     * @param viewModel the view model this view displays
     * @param controller the controller the Export button calls
     */
    public ExportJournalView(ExportJournalViewModel viewModel, ExportJournalController controller) {
        this.viewModel = viewModel;
        this.controller = controller;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(8, 0));
        setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));
        add(messageLabel, BorderLayout.CENTER);
        add(exportButton, BorderLayout.EAST);

        exportButton.addActionListener(e -> chooseFileAndExport());
    }

    private void chooseFileAndExport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export journal");
        chooser.setFileFilter(new FileNameExtensionFilter("Web page (html)", "html"));
        chooser.setSelectedFile(new File("travel-journal.html"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        String path = chooser.getSelectedFile().getAbsolutePath();
        if (!path.toLowerCase(Locale.ROOT).endsWith(".html")) {
            path += ".html";
        }
        controller.execute(viewModel.getState().getTripId(), path, false);
    }

    private void askToReplace(String path) {
        int answer = JOptionPane.showConfirmDialog(this,
                new File(path).getName() + " already exists. Do you want to replace it?",
                "Replace file?", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            controller.execute(viewModel.getState().getTripId(), path, true);
        }
        else {
            messageLabel.setForeground(STATUS_COLOR);
            messageLabel.setText("Export cancelled.");
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        ExportJournalState state = (ExportJournalState) evt.getNewValue();
        if (state.getPendingReplacePath() != null) {
            String path = state.getPendingReplacePath();
            state.setPendingReplacePath(null);
            // Ask after this update finishes, so the follow-up export is not nested inside it.
            SwingUtilities.invokeLater(() -> askToReplace(path));
            messageLabel.setText(" ");
        }
        else if (state.getErrorMessage() != null) {
            messageLabel.setForeground(ERROR_COLOR);
            messageLabel.setText(state.getErrorMessage());
        }
        else if (state.getStatusMessage() != null) {
            messageLabel.setForeground(STATUS_COLOR);
            messageLabel.setText(state.getStatusMessage());
        }
        else {
            messageLabel.setText(" ");
        }
    }

    public String getViewName() {
        return viewModel.getViewName();
    }
}
