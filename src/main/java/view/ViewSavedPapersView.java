package view;

import interface_adapter.view_saved_papers.ViewSavedPapersController;
import interface_adapter.view_saved_papers.ViewSavedPapersState;
import interface_adapter.view_saved_papers.ViewSavedPapersViewModel;
import interface_adapter.view_saved_papers.ViewSavedPapersViewModelListener;
import interface_adapter.remove_paper.RemovePaperController;
import interface_adapter.remove_paper.RemovePaperViewModel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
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
    private RemovePaperController removeController;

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
        paperList.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                showRemoveMenu(event);
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                showRemoveMenu(event);
            }
        });
        stateChanged();
    }

    public void setViewSavedPapersController(ViewSavedPapersController controller) {
        this.controller = controller;
        refreshButton.setEnabled(true);
    }

    public void connectRemovePaper(RemovePaperController removeController, RemovePaperViewModel removeModel) {
        this.removeController = removeController;
        removeModel.addListener(() -> {
            final String message = removeModel.getState().getMessage();
            if (!message.isEmpty()) {
                // Refresh before displaying the result, including when a stale paper was already removed.
                controller.execute();
                showRemoveMessage(message);
            }
        });
    }

    private void showRemoveMenu(MouseEvent event) {
        if (!event.isPopupTrigger() || removeController == null || controller == null) {
            return;
        }
        final int row = paperList.locationToIndex(event.getPoint());
        // JList returns the nearest row even for blank space: verify its actual bounds.
        if (row < 0 || !paperList.getCellBounds(row, row).contains(event.getPoint())) {
            return;
        }
        paperList.setSelectedIndex(row);
        final String url = papers.getElementAt(row);
        final JPopupMenu menu = new JPopupMenu();
        final JMenuItem removeItem = new JMenuItem("Remove Paper");
        removeItem.addActionListener(action -> {
            try {
                removeController.execute(url);
            } catch (RuntimeException exception) {
                showRemoveMessage("Remove failed. Please refresh your library and try again.");
            }
        });
        menu.add(removeItem);
        showPaperMenu(menu, event.getX(), event.getY());
    }

    protected void showPaperMenu(JPopupMenu menu, int x, int y) {
        menu.show(paperList, x, y);
    }

    protected void showRemoveMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Remove Paper", JOptionPane.INFORMATION_MESSAGE);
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
