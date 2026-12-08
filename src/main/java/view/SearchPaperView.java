package view;

import interface_adapter.save_paper.SavePaperController;
import interface_adapter.save_paper.SavePaperViewModel;
import interface_adapter.search_paper.SearchPaperController;
import interface_adapter.search_paper.SearchPaperState;
import interface_adapter.search_paper.SearchPaperState.PaperEntry;
import interface_adapter.search_paper.SearchPaperViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;

/**
 * Java Swing View for searching academic papers across multiple biomedical/preprint sources.
 * Depends strictly on Interface Adapter classes (ViewModel, State, Controller) per Clean Architecture.
 */
public class SearchPaperView extends JPanel implements PropertyChangeListener {
    private static final String ALL_GENES_OPTION = "All Genes";
    private static final Color ERROR_COLOR = new Color(180, 35, 24);
    private static final Color STATUS_COLOR = new Color(52, 64, 84);

    private final SearchPaperViewModel viewModel;
    private SearchPaperController controller;
    private boolean asyncExecution = true;
    private SavePaperController saveController;
    private Consumer<PaperEntry> commentsNavigator;

    private final JTextField queryField = new JTextField(26);
    private final JSpinner maxCountSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 100, 1));
    private final JButton searchButton = new JButton(SearchPaperViewModel.SEARCH_BUTTON_LABEL);
    private final JComboBox<String> geneFilterCombo = new JComboBox<>(new String[] {ALL_GENES_OPTION});
    private final JLabel statusLabel = new JLabel();
    private final JProgressBar loadingBar = new JProgressBar();

    private final PaperTableModel tableModel = new PaperTableModel();
    private final JTable resultsTable = new JTable(tableModel);

    private final JTextArea detailTitleArea = createReadOnlyArea(2, true);
    private final JLabel detailSourceValue = new JLabel("-");
    private final JLabel detailAuthorsValue = new JLabel("-");
    private final JLabel detailDoiValue = new JLabel("-");
    private final JLabel detailGenesValue = new JLabel("-");
    private final JLabel detailLinkValue = new JLabel("-");
    private final JTextArea detailAbstractArea = createReadOnlyArea(10, false);
    private final JButton openLinkButton = new JButton(SearchPaperViewModel.OPEN_LINK_BUTTON_LABEL);
    private final JButton copyLinkButton = new JButton("Copy Link");
    private final JButton savePaperButton = new JButton(SearchPaperViewModel.SAVE_PAPER_BUTTON_LABEL);
    private final JButton commentsButton = new JButton("Comments");

    private List<PaperEntry> allCurrentResults = new ArrayList<>();
    private boolean updatingGeneCombo = false;

    public SearchPaperView(SearchPaperViewModel viewModel) {
        this(viewModel, null);
    }

    public SearchPaperView(SearchPaperViewModel viewModel, SearchPaperController controller) {
        this.viewModel = viewModel;
        this.controller = controller;
        this.viewModel.addPropertyChangeListener(this);

        initComponents();
        applyState(viewModel.getState());
    }

    public String getViewName() {
        return SearchPaperViewModel.VIEW_NAME;
    }

    public void setSearchPaperController(SearchPaperController controller) {
        this.controller = controller;
    }

    public void setCommentsNavigator(Consumer<PaperEntry> navigator) {
        commentsNavigator = navigator;
        commentsButton.setVisible(navigator != null);
        updateCommentsButton();
    }

    public void connectSavePaper(SavePaperController controller, SavePaperViewModel saveModel) {
        this.saveController = controller;
        saveModel.addListener(() -> {
            String message = saveModel.getState().getMessage();
            if (!message.isEmpty()) {
                showSaveMessage(message);
            }
        });
        updateSavePaperButton();
    }

    protected void showSaveMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Save Paper", JOptionPane.INFORMATION_MESSAGE);
    }

    protected void showPaperMenu(JPopupMenu menu, int x, int y) {
        menu.show(resultsTable, x, y);
    }

    private void showSaveMenu(MouseEvent event) {
        final boolean contextClick = event.isPopupTrigger()
                || SwingUtilities.isRightMouseButton(event)
                || (event.isControlDown() && SwingUtilities.isLeftMouseButton(event));
        if (!contextClick || viewModel.getState().isLoading()) {
            return;
        }
        int row = resultsTable.rowAtPoint(event.getPoint());
        if (row < 0) {
            return;
        }
        resultsTable.setRowSelectionInterval(row, row);
        // Capture the clicked paper so later selection/filter changes cannot save another row.
        final PaperEntry paper = tableModel.getEntryAt(resultsTable.convertRowIndexToModel(row));
        JPopupMenu menu = new JPopupMenu();
        JMenuItem saveItem = new JMenuItem(SearchPaperViewModel.SAVE_PAPER_BUTTON_LABEL);
        saveItem.setEnabled(saveController != null);
        saveItem.addActionListener(action -> savePaper(paper));
        menu.add(saveItem);
        showPaperMenu(menu, event.getX(), event.getY());
    }

    /**
     * Saves the given paper; shared by the right-click menu and the Save Paper button.
     */
    private void savePaper(PaperEntry paper) {
        if (saveController == null || paper == null) {
            return;
        }
        try {
            saveController.execute(paper.getLink());
        } catch (RuntimeException exception) {
            showSaveMessage("Save failed. Please try again.");
        }
    }

    private void saveSelectedPaper() {
        savePaper(getSelectedEntry());
    }

    private PaperEntry getSelectedEntry() {
        int row = resultsTable.getSelectedRow();
        return row < 0 ? null : tableModel.getEntryAt(resultsTable.convertRowIndexToModel(row));
    }

    /**
     * Enabled only when a paper with a link is selected, saving is wired, and no search is running.
     */
    private void updateSavePaperButton() {
        PaperEntry entry = getSelectedEntry();
        boolean loading = viewModel.getState() != null && viewModel.getState().isLoading();
        savePaperButton.setEnabled(saveController != null && !loading
                && entry != null && !entry.getLink().isEmpty());
    }

    public void setAsyncExecution(boolean asyncExecution) {
        this.asyncExecution = asyncExecution;
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(14, 16, 14, 16));
        setPreferredSize(new Dimension(1020, 660));

        commentsButton.setName("search.comments");
        geneFilterCombo.setName("search.genes");
        commentsButton.setVisible(false);
        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildCenterSplitPane(), BorderLayout.CENTER);

        // Wire user actions
        searchButton.addActionListener(e -> triggerSearch());
        queryField.addActionListener(e -> triggerSearch());
        geneFilterCombo.addActionListener(e -> {
            if (!updatingGeneCombo) {
                applyGeneFilter();
            }
        });

        resultsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateDetailPaneFromSelection();
            }
        });

        resultsTable.addMouseListener(new MouseAdapter() {
            private boolean handledOnPress;

            @Override
            public void mousePressed(MouseEvent event) {
                handledOnPress = event.isPopupTrigger()
                        || SwingUtilities.isRightMouseButton(event)
                        || (event.isControlDown() && SwingUtilities.isLeftMouseButton(event));
                showSaveMenu(event);
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                if (!handledOnPress) {
                    showSaveMenu(event);
                }
                handledOnPress = false;
            }
        });

        openLinkButton.addActionListener(e -> openSelectedPaperLink());
        copyLinkButton.addActionListener(e -> copySelectedPaperLink());
        savePaperButton.addActionListener(e -> saveSelectedPaper());
        commentsButton.addActionListener(e -> {
            PaperEntry paper = selectedPaper();
            if (commentsNavigator != null && paper != null && !paper.getLink().isBlank()
                    && !viewModel.getState().isLoading()) {
                commentsNavigator.accept(paper);
            }
        });
    }

    private JPanel buildTopPanel() {
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));

        JLabel headerLabel = new JLabel(SearchPaperViewModel.TITLE_LABEL);
        headerLabel.setFont(headerLabel.getFont().deriveFont(Font.BOLD, 20f));
        headerLabel.setAlignmentX(LEFT_ALIGNMENT);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        searchRow.setAlignmentX(LEFT_ALIGNMENT);
        searchRow.add(new JLabel(SearchPaperViewModel.QUERY_LABEL));
        queryField.setToolTipText("Search by gene symbol (e.g., BRCA1, TP53), topic, or paper title");
        searchRow.add(queryField);
        searchRow.add(new JLabel(SearchPaperViewModel.MAX_COUNT_LABEL));
        searchRow.add(maxCountSpinner);
        searchRow.add(searchButton);

        JPanel filterAndStatusRow = new JPanel(new BorderLayout(12, 4));
        filterAndStatusRow.setAlignmentX(LEFT_ALIGNMENT);

        JPanel statusLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        statusLabel.setForeground(STATUS_COLOR);
        loadingBar.setIndeterminate(true);
        loadingBar.setPreferredSize(new Dimension(110, 14));
        loadingBar.setVisible(false);
        statusLeft.add(statusLabel);
        statusLeft.add(loadingBar);

        JPanel filterRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        filterRight.add(new JLabel(SearchPaperViewModel.GENE_FILTER_LABEL));
        geneFilterCombo.setPreferredSize(new Dimension(170, 26));
        filterRight.add(geneFilterCombo);

        filterAndStatusRow.add(statusLeft, BorderLayout.CENTER);
        filterAndStatusRow.add(filterRight, BorderLayout.EAST);

        topContainer.add(headerLabel);
        topContainer.add(Box.createVerticalStrut(4));
        topContainer.add(searchRow);
        topContainer.add(filterAndStatusRow);
        return topContainer;
    }

    private JSplitPane buildCenterSplitPane() {
        resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultsTable.setRowHeight(28);
        resultsTable.setFillsViewportHeight(true);
        resultsTable.getColumnModel().getColumn(0).setMaxWidth(44);
        resultsTable.getColumnModel().getColumn(1).setPreferredWidth(300);
        resultsTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        resultsTable.getColumnModel().getColumn(3).setPreferredWidth(120);

        JScrollPane tableScroll = new JScrollPane(resultsTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Search Results"));

        JPanel detailPanel = buildDetailPanel();

        // JSplitPane never shrinks a side below its minimum size. Without these, the minimum
        // width follows the longest unwrapped text (e.g. a long author list), so resizing the
        // window shoves the divider instead of keeping the column ratio.
        tableScroll.setMinimumSize(new Dimension(160, 0));
        detailPanel.setMinimumSize(new Dimension(240, 0));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, detailPanel);
        splitPane.setResizeWeight(0.54);
        splitPane.setDividerLocation(540);
        return splitPane;
    }

    private JPanel buildDetailPanel() {
        JPanel detailPanel = new JPanel(new BorderLayout(8, 8));
        detailPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Paper Details"),
                new EmptyBorder(8, 10, 8, 10)));

        JPanel metadataBox = new JPanel();
        metadataBox.setLayout(new BoxLayout(metadataBox, BoxLayout.Y_AXIS));

        detailTitleArea.setBorder(new EmptyBorder(0, 0, 6, 0));
        detailTitleArea.setAlignmentX(LEFT_ALIGNMENT);
        metadataBox.add(detailTitleArea);
        metadataBox.add(createMetadataRow("Source: ", detailSourceValue));
        metadataBox.add(createMetadataRow("Authors: ", detailAuthorsValue));
        metadataBox.add(createMetadataRow("DOI: ", detailDoiValue));
        metadataBox.add(createMetadataRow("Genes: ", detailGenesValue));
        metadataBox.add(createMetadataRow("Link: ", detailLinkValue));

        JScrollPane abstractScroll = new JScrollPane(detailAbstractArea);
        abstractScroll.setBorder(BorderFactory.createTitledBorder("Abstract"));

        // Reserve both rows so narrow panels and enlarged fonts cannot clip wrapped actions.
        JPanel actionRow = new JPanel(new java.awt.GridLayout(2, 2, 8, 6));
        openLinkButton.setEnabled(false);
        copyLinkButton.setEnabled(false);
        savePaperButton.setEnabled(false);
        actionRow.add(openLinkButton);
        actionRow.add(copyLinkButton);
        actionRow.add(savePaperButton);
        actionRow.add(commentsButton);

        detailPanel.add(metadataBox, BorderLayout.NORTH);
        detailPanel.add(abstractScroll, BorderLayout.CENTER);
        detailPanel.add(actionRow, BorderLayout.SOUTH);
        return detailPanel;
    }

    private JPanel createMetadataRow(String labelText, JLabel valueLabel) {
        JPanel row = new JPanel(new BorderLayout(4, 2));
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setBorder(new EmptyBorder(2, 0, 2, 0));
        JLabel keyLabel = new JLabel(labelText);
        // Keep the exact (possibly fractional) size: deriveFont(int) would round it, and
        // FontScaleManager relies on the size to tell default-derived fonts from explicit ones.
        keyLabel.setFont(keyLabel.getFont().deriveFont(Font.BOLD, keyLabel.getFont().getSize2D()));
        row.add(keyLabel, BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.CENTER);
        return row;
    }

    private static JTextArea createReadOnlyArea(int rows, boolean boldTitle) {
        JTextArea area = new JTextArea(rows, 28);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        if (boldTitle) {
            area.setFont(area.getFont().deriveFont(Font.BOLD, 15f));
        }
        return area;
    }

    private void triggerSearch() {
        if (controller == null) {
            statusLabel.setForeground(ERROR_COLOR);
            statusLabel.setText("Search controller is not connected.");
            return;
        }

        String query = queryField.getText();
        int maxCount = (Integer) maxCountSpinner.getValue();

        SearchPaperState loadingState = new SearchPaperState(viewModel.getState());
        loadingState.setQuery(query);
        loadingState.setMaxCount(maxCount);
        loadingState.setLoading(true);
        loadingState.setErrorMessage(null);
        loadingState.setStatusMessage("Searching arXiv and Europe PMC...");
        viewModel.setState(loadingState);
        viewModel.firePropertyChanged();

        if (!asyncExecution) {
            controller.execute(query, maxCount);
            return;
        }

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                controller.execute(query, maxCount);
                return null;
            }
        };
        worker.execute();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (SwingUtilities.isEventDispatchThread()) {
            applyState(viewModel.getState());
        } else {
            SwingUtilities.invokeLater(() -> applyState(viewModel.getState()));
        }
    }

    private void applyState(SearchPaperState state) {
        if (state == null) {
            return;
        }

        boolean loading = state.isLoading();
        searchButton.setEnabled(!loading);
        updateCommentsButton();
        queryField.setEnabled(!loading);
        maxCountSpinner.setEnabled(!loading);
        loadingBar.setVisible(loading);

        if (!queryField.getText().equals(state.getQuery()) && !state.getQuery().isEmpty()) {
            queryField.setText(state.getQuery());
        }

        if (state.getErrorMessage() != null && !state.getErrorMessage().isEmpty()) {
            statusLabel.setForeground(ERROR_COLOR);
            statusLabel.setText(state.getErrorMessage());
        } else {
            statusLabel.setForeground(STATUS_COLOR);
            statusLabel.setText(state.getStatusMessage());
        }

        if (!loading) {
            allCurrentResults = new ArrayList<>(state.getResults());
            refreshGeneFilterOptions(allCurrentResults);
            applyGeneFilter();
        }
        updateSavePaperButton();
    }

    private void refreshGeneFilterOptions(List<PaperEntry> entries) {
        Map<String, Integer> geneCounts = new LinkedHashMap<>();
        Map<String, String> canonicalDisplay = new LinkedHashMap<>();

        for (PaperEntry entry : entries) {
            for (String gene : entry.getGenes()) {
                String lower = gene.toLowerCase(Locale.ROOT);
                canonicalDisplay.putIfAbsent(lower, gene);
                String display = canonicalDisplay.get(lower);
                geneCounts.put(display, geneCounts.getOrDefault(display, 0) + 1);
            }
        }

        updatingGeneCombo = true;
        try {
            geneFilterCombo.removeAllItems();
            geneFilterCombo.addItem(ALL_GENES_OPTION);
            for (Map.Entry<String, Integer> item : geneCounts.entrySet()) {
                geneFilterCombo.addItem(item.getKey() + " (" + item.getValue() + ")");
            }
            geneFilterCombo.setSelectedIndex(0);
        } finally {
            updatingGeneCombo = false;
        }
    }

    private void applyGeneFilter() {
        String selected = (String) geneFilterCombo.getSelectedItem();
        List<PaperEntry> filtered = new ArrayList<>();

        if (selected == null || ALL_GENES_OPTION.equals(selected)) {
            filtered.addAll(allCurrentResults);
        } else {
            int parenIdx = selected.lastIndexOf(" (");
            String targetGene = (parenIdx > 0 ? selected.substring(0, parenIdx) : selected)
                    .toLowerCase(Locale.ROOT);
            for (PaperEntry entry : allCurrentResults) {
                for (String gene : entry.getGenes()) {
                    if (gene.toLowerCase(Locale.ROOT).equals(targetGene)) {
                        filtered.add(entry);
                        break;
                    }
                }
            }
        }

        tableModel.setEntries(filtered);
        if (!filtered.isEmpty()) {
            resultsTable.setRowSelectionInterval(0, 0);
        } else {
            clearDetailPane();
        }
    }

    private PaperEntry selectedPaper() {
        int row = resultsTable.getSelectedRow();
        return row < 0 ? null : tableModel.getEntryAt(resultsTable.convertRowIndexToModel(row));
    }

    private void updateCommentsButton() {
        PaperEntry paper = selectedPaper();
        commentsButton.setEnabled(commentsNavigator != null && paper != null
                && !paper.getLink().isBlank() && !viewModel.getState().isLoading());
    }

    private void updateDetailPaneFromSelection() {
        PaperEntry entry = selectedPaper();
        if (entry == null) {
            clearDetailPane();
            return;
        }

        detailTitleArea.setText(entry.getTitle());
        detailTitleArea.setCaretPosition(0);
        detailSourceValue.setText(entry.getSourceLabel());
        detailAuthorsValue.setText(entry.getAuthors().isEmpty() ? "(Unknown authors)" : entry.getAuthors());
        detailDoiValue.setText(entry.getDoi().isEmpty() ? "(Preprint / No DOI)" : entry.getDoi());
        detailGenesValue.setText(entry.getGenes().isEmpty()
                ? "(None detected)"
                : String.join(", ", entry.getGenes()));
        detailLinkValue.setText(entry.getLink().isEmpty() ? "-" : entry.getLink());

        detailAbstractArea.setText(entry.getPaperAbstract().isEmpty()
                ? "(No abstract available.)"
                : entry.getPaperAbstract());
        detailAbstractArea.setCaretPosition(0);

        boolean hasLink = !entry.getLink().isEmpty();
        openLinkButton.setEnabled(hasLink);
        copyLinkButton.setEnabled(hasLink);
        updateSavePaperButton();
        updateCommentsButton();
    }

    private void clearDetailPane() {
        commentsButton.setEnabled(false);
        detailTitleArea.setText("Select a paper to view its details");
        detailSourceValue.setText("-");
        detailAuthorsValue.setText("-");
        detailDoiValue.setText("-");
        detailGenesValue.setText("-");
        detailLinkValue.setText("-");
        detailAbstractArea.setText("");
        openLinkButton.setEnabled(false);
        copyLinkButton.setEnabled(false);
        savePaperButton.setEnabled(false);
    }

    private void openSelectedPaperLink() {
        PaperEntry entry = tableModel.getEntryAt(resultsTable.getSelectedRow());
        if (entry == null || entry.getLink().isEmpty()) {
            return;
        }
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI.create(entry.getLink()));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to open link: " + ex.getMessage(),
                    "Browser Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void copySelectedPaperLink() {
        PaperEntry entry = tableModel.getEntryAt(resultsTable.getSelectedRow());
        if (entry == null || entry.getLink().isEmpty()) {
            return;
        }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                new StringSelection(entry.getLink()), null);
        statusLabel.setForeground(STATUS_COLOR);
        statusLabel.setText("Copied link to clipboard: " + entry.getLink());
    }

    // Package-private accessors for UI/integration testing
    JTable getResultsTable() {
        return resultsTable;
    }

    JButton getSavePaperButton() {
        return savePaperButton;
    }

    JLabel getStatusLabel() {
        return statusLabel;
    }

    private static final class PaperTableModel extends AbstractTableModel {
        private static final String[] COLUMNS = {"#", "Title", "Genes", "Source"};
        private List<PaperEntry> entries = new ArrayList<>();

        void setEntries(List<PaperEntry> newEntries) {
            this.entries = newEntries == null ? new ArrayList<>() : new ArrayList<>(newEntries);
            fireTableDataChanged();
        }

        PaperEntry getEntryAt(int row) {
            if (row < 0 || row >= entries.size()) {
                return null;
            }
            return entries.get(row);
        }

        @Override
        public int getRowCount() {
            return entries.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            PaperEntry entry = entries.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return rowIndex + 1;
                case 1:
                    return entry.getTitle();
                case 2:
                    return entry.getGenes().isEmpty() ? "-" : String.join(", ", entry.getGenes());
                case 3:
                    return entry.getSourceLabel();
                default:
                    return "";
            }
        }
    }
}
