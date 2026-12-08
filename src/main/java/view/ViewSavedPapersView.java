package view;

import interface_adapter.open_pdf.OpenPdfController;
import interface_adapter.open_pdf.OpenPdfState;
import interface_adapter.open_pdf.OpenPdfViewModel;
import interface_adapter.remove_paper.RemovePaperController;
import interface_adapter.remove_paper.RemovePaperViewModel;
import interface_adapter.remove_paper.RemovePaperViewModelListener;
import interface_adapter.view_saved_papers.ViewSavedPapersController;
import interface_adapter.view_saved_papers.ViewSavedPapersState;
import interface_adapter.view_saved_papers.ViewSavedPapersViewModel;
import interface_adapter.view_saved_papers.ViewSavedPapersViewModelListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.function.Function;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;

public class ViewSavedPapersView extends JPanel implements ViewSavedPapersViewModelListener {
    /**
     * Width of the PDF column.
     */
    private static final int PDF_COLUMN_WIDTH = 220;
    private final ViewSavedPapersViewModel viewModel;
    private final DefaultListModel<String> papers = new DefaultListModel<>();
    private final JList<String> paperList = new JList<>(papers);
    private final JLabel countLabel = new JLabel();
    private final JLabel messageLabel = new JLabel();
    private final JButton openButton = new JButton("Open Paper");
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton openPdfButton = new JButton("Open PDF");
    private ViewPapersByGeneView geneSearchView;
    private ViewSavedPapersController controller;
    private RemovePaperController removeController;
    private OpenPdfController openPdfController;
    // The PDF attached to a paper (its id and file name), or null. Set by connectOpenPdf.
    private Function<String, String> pdfIdForPaper = url -> null;
    private Function<String, String> pdfNameForPaper = url -> null;

    public ViewSavedPapersView(ViewSavedPapersViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addListener(this);
        setLayout(new BorderLayout(8, 8));
        add(countLabel, BorderLayout.NORTH);
        paperList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        paperList.setCellRenderer(new PaperRowRenderer());
        final JScrollPane scrollPane = new JScrollPane(paperList);
        scrollPane.setColumnHeaderView(columnHeader());
        add(scrollPane, BorderLayout.CENTER);
        final JPanel buttons = new JPanel();
        buttons.add(openButton);
        buttons.add(openPdfButton);
        buttons.add(refreshButton);
        buttons.add(deleteButton);
        final JPanel footer = new JPanel(new BorderLayout());
        footer.add(messageLabel, BorderLayout.NORTH);
        footer.add(buttons, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
        refreshButton.setEnabled(false);
        paperList.addListSelectionListener(event -> {
            if (paperList.getSelectedValue() != null && geneSearchView != null) {
                geneSearchView.clearSelection();
            }
            updateButtons();
        });
        refreshButton.addActionListener(event -> controller.execute());
        deleteButton.addActionListener(event -> removePaper(selectedPaperUrl()));
        openButton.addActionListener(event -> openSelectedPaper());
        openPdfButton.addActionListener(event -> openSelectedPdf());
        paperList.addMouseListener(new MouseAdapter() {
            private boolean handledOnPress;

            @Override
            public void mousePressed(MouseEvent event) {
                handledOnPress = isContextClick(event);
                showRemoveMenu(event);
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                if (!handledOnPress) {
                    showRemoveMenu(event);
                }
                handledOnPress = false;
            }
        });
        stateChanged();
    }

    public void setViewSavedPapersController(ViewSavedPapersController controller) {
        this.controller = controller;
        refreshButton.setEnabled(true);
        updateButtons();
    }

    public void connectRemovePaper(RemovePaperController removeController, RemovePaperViewModel removeModel) {
        this.removeController = removeController;
        updateButtons();
        removeModel.addListener(new RemovePaperViewModelListener() {
            @Override
            public void stateChanged() {
                final String message = removeModel.getState().getMessage();
                if (!message.isEmpty()) {
                    controller.execute();
                    showRemoveMessage(message);
                }
            }
        });
    }

    private static boolean isContextClick(MouseEvent event) {
        return event.isPopupTrigger() || javax.swing.SwingUtilities.isRightMouseButton(event)
                || (event.isControlDown() && javax.swing.SwingUtilities.isLeftMouseButton(event));
    }

    private void showRemoveMenu(MouseEvent event) {
        if (!isContextClick(event) || removeController == null || controller == null) {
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
        removeItem.addActionListener(action -> removePaper(url));
        menu.add(removeItem);
        showPaperMenu(menu, event.getX(), event.getY());
    }

    private void removePaper(String url) {
        if (url == null || removeController == null || controller == null) {
            return;
        }
        try {
            removeController.execute(url);
        } catch (RuntimeException exception) {
            showRemoveMessage("Remove failed. Please refresh your library and try again.");
        }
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
        if (geneSearchView != null) {
            geneSearchView.refreshResults();
        }
        updateButtons();
    }

    /**
     * Open Paper needs a selected paper; Open PDF also needs that paper to have a PDF.
     */
    private void updateButtons() {
        final String url = selectedPaperUrl();
        openButton.setEnabled(url != null);
        deleteButton.setEnabled(url != null && removeController != null && controller != null);
        openPdfButton.setEnabled(url != null && openPdfController != null
                && pdfIdForPaper.apply(url) != null);
    }

    /**
     * Shows each paper's attached PDF in the PDF column and lets Open PDF open it (use case 4.3).
     *
     * @param pdfIdForPaper   gives the id of the PDF attached to a paper, or null
     * @param pdfNameForPaper gives the file name of the PDF attached to a paper, or null
     */
    public void connectOpenPdf(OpenPdfController openPdfController, OpenPdfViewModel openPdfModel,
                               Function<String, String> pdfIdForPaper,
                               Function<String, String> pdfNameForPaper) {
        this.openPdfController = openPdfController;
        this.pdfIdForPaper = pdfIdForPaper;
        this.pdfNameForPaper = pdfNameForPaper;
        openPdfModel.addListener(() -> {
            final OpenPdfState state = openPdfModel.getState();
            if (state.getFilePath().isEmpty()) {
                showOpenError(state.getMessage());
            } else {
                openPdfFile(state.getFileName(), state.getFilePath());
            }
        });
        paperList.repaint();
        updateButtons();
    }

    private void openSelectedPdf() {
        final String url = selectedPaperUrl();
        final String pdfId = url == null ? null : pdfIdForPaper.apply(url);
        if (pdfId != null) {
            openPdfController.execute(pdfId);
        }
    }

    /**
     * Opens the PDF in the computer's PDF viewer.
     */
    protected void openPdfFile(String fileName, String filePath) {
        try {
            Desktop.getDesktop().open(new File(filePath));
        } catch (IOException | UnsupportedOperationException | IllegalArgumentException exception) {
            showOpenError("Could not open " + fileName + ".");
        }
    }

    /**
     * The "Paper | PDF" header above the list.
     */
    private JPanel columnHeader() {
        final JPanel header = new JPanel(new BorderLayout());
        header.add(new JLabel(" Paper"), BorderLayout.CENTER);
        final JLabel pdfHeader = new JLabel("PDF");
        pdfHeader.setPreferredSize(new Dimension(PDF_COLUMN_WIDTH, pdfHeader.getPreferredSize().height));
        header.add(pdfHeader, BorderLayout.EAST);
        return header;
    }

    /**
     * Draws one saved paper as two columns: its link, and its attached PDF (or "—").
     */
    private final class PaperRowRenderer extends JPanel implements ListCellRenderer<String> {
        private final JLabel paperLabel = new JLabel();
        private final JLabel pdfLabel = new JLabel();

        PaperRowRenderer() {
            super(new BorderLayout());
            setOpaque(true);
            pdfLabel.setPreferredSize(new Dimension(PDF_COLUMN_WIDTH, pdfLabel.getPreferredSize().height));
            add(paperLabel, BorderLayout.CENTER);
            add(pdfLabel, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends String> list, String url,
                                                      int index, boolean selected, boolean focused) {
            final String pdfName = pdfNameForPaper.apply(url);
            paperLabel.setText(" " + url);
            pdfLabel.setText(pdfName == null ? "\u2014" : pdfName);
            setBackground(selected ? list.getSelectionBackground() : list.getBackground());
            paperLabel.setForeground(selected ? list.getSelectionForeground() : list.getForeground());
            pdfLabel.setForeground(selected ? list.getSelectionForeground() : list.getForeground());
            setToolTipText(url);
            return this;
        }
    }

    /**
     * Splits only the content above the existing full-width footer.
     */
    public void connectGeneSearch(ViewPapersByGeneView searchView) {
        this.geneSearchView = searchView;
        final java.awt.BorderLayout layout = (java.awt.BorderLayout) getLayout();
        final Component list = layout.getLayoutComponent(BorderLayout.CENTER);
        remove(list);
        remove(countLabel);
        final JPanel allPapers = new JPanel(new BorderLayout(8, 8));
        allPapers.add(countLabel, BorderLayout.NORTH);
        allPapers.add(list, BorderLayout.CENTER);
        final JPanel columns = new JPanel(new java.awt.GridLayout(1, 2, 12, 0));
        columns.add(allPapers);
        columns.add(searchView);
        add(columns, BorderLayout.CENTER);
        searchView.setSelectionListener(url -> {
            if (url != null) {
                paperList.clearSelection();
            }
            updateButtons();
        });
        revalidate();
    }

    private String selectedPaperUrl() {
        final String left = paperList.getSelectedValue();
        return left != null || geneSearchView == null ? left : geneSearchView.getSelectedUrl();
    }

    private void openSelectedPaper() {
        final String url = selectedPaperUrl();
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
        } catch (URISyntaxException | IllegalArgumentException exception) {
            showOpenError("This paper's link is invalid.");
        } catch (IOException | SecurityException exception) {
            showOpenError("Could not open the paper. Please try opening its URL manually.");
        }
    }

    private void showOpenError(String message) {
        JOptionPane.showMessageDialog(this, message, "Open Paper", JOptionPane.ERROR_MESSAGE);
    }
}