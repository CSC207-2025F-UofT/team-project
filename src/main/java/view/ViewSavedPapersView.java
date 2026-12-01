package view;

import interface_adapter.view_saved_papers.ViewSavedPapersController;
import interface_adapter.view_saved_papers.ViewSavedPapersState;
import interface_adapter.view_saved_papers.ViewSavedPapersViewModel;
import interface_adapter.view_saved_papers.ViewSavedPapersViewModelListener;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

public class ViewSavedPapersView extends JPanel implements ViewSavedPapersViewModelListener {
    private final ViewSavedPapersViewModel viewModel;
    private final DefaultListModel<String> papers = new DefaultListModel<>();
    private final JList<String> paperList = new JList<>(papers);
    private final JLabel countLabel = new JLabel();
    private final JLabel messageLabel = new JLabel();
    private final JButton openButton = new JButton("Open Paper");
    private final JButton refreshButton = new JButton("Refresh");
    private ViewSavedPapersController controller;

    public ViewSavedPapersView(ViewSavedPapersViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addListener(this);
        setLayout(new BorderLayout(8, 8));
        add(countLabel, BorderLayout.NORTH);
        paperList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(paperList), BorderLayout.CENTER);
        final JPanel buttons = new JPanel();
        buttons.add(openButton);
        buttons.add(refreshButton);
        final JPanel footer = new JPanel(new BorderLayout());
        footer.add(messageLabel, BorderLayout.NORTH);
        footer.add(buttons, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
        refreshButton.setEnabled(false);
        paperList.addListSelectionListener(event ->
                openButton.setEnabled(paperList.getSelectedValue() != null));
        refreshButton.addActionListener(event -> controller.execute());
        openButton.addActionListener(event -> openSelectedPaper());
        stateChanged();
    }

    public void setViewSavedPapersController(ViewSavedPapersController controller) {
        this.controller = controller;
        refreshButton.setEnabled(true);
    }

    @Override
    public void stateChanged() {
        final String selectedUrl = paperList.getSelectedValue();
        final ViewSavedPapersState state = viewModel.getState();
        papers.clear();
        state.getSavedUrls().forEach(papers::addElement);
        if (selectedUrl != null && state.getSavedUrls().contains(selectedUrl)) {
            paperList.setSelectedValue(selectedUrl, true);
        }
        countLabel.setText("Saved papers: " + papers.size());
        messageLabel.setText(state.getMessage());
        openButton.setEnabled(paperList.getSelectedValue() != null);
    }

    private void openSelectedPaper() {
        final String url = paperList.getSelectedValue();
        if (url == null) {
            return;
        }
        try {
            final URI uri = new URI(url);
            final String scheme = uri.getScheme();
            if (!("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme))
                    || uri.getHost() == null) {
                showOpenError("This paper does not have a valid HTTP or HTTPS link.");
                return;
            }
            if (!Desktop.isDesktopSupported()
                    || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                showOpenError("Opening a browser is not supported on this computer.");
                return;
            }
            Desktop.getDesktop().browse(uri);
        }
        catch (URISyntaxException | IllegalArgumentException exception) {
            showOpenError("This paper's link is invalid.");
        }
        catch (IOException | SecurityException exception) {
            showOpenError("Could not open the paper. Please try opening its URL manually.");
        }
    }

    private void showOpenError(String message) {
        JOptionPane.showMessageDialog(this, message, "Open Paper", JOptionPane.ERROR_MESSAGE);
    }
}
