package view.search_dialog;

import interface_adapter.DialogActivationController;
import interface_adapter.body_code_search.BodySelectionController;
import interface_adapter.body_code_search.MajorBodySearchViewModel;
import interface_adapter.body_code_search.SearchState;
import interface_adapter.body_code_search.SearchModeController;
import interface_adapter.body_code_search.SearchViewModel;
import interface_adapter.body_code_search.SearchViewModelListener;
import interface_adapter.body_code_search.SmallBodySearchViewModel;
import use_case.body_code_search.SearchOutputData;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Modal dialog that coordinates body-search cards, results, and body confirmation. */
public class SearchView extends JDialog implements SearchViewModelListener {

    private static final int MINIMUM_WIDTH = 600;
    private static final int MINIMUM_HEIGHT = 400;

    private final SearchViewModel searchViewModel;

    private final CardLayout searchSettingsCardLayout = new CardLayout();
    private final JPanel searchSettingsCard = new JPanel(searchSettingsCardLayout);
    private final DefaultTableModel resultsTableModel = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable resultsTable = new JTable(resultsTableModel);
    private final JLabel resultsStatus = new JLabel(" ");
    private final JButton cancelButton = new JButton("Cancel");
    private final JButton confirmButton = new JButton("Confirm");

    private final JToggleButton majorToggle = new JToggleButton("Major Body");
    private final JToggleButton smallToggle = new JToggleButton("Small Body");
    private DialogActivationController dialogActivationController;
    private BodySelectionController bodySelectionController;
    private SearchOutputData renderedOutputData;

    /** Creates the dialog with its view model, mode controller, and search cards. */
    public SearchView(SearchViewModel searchViewModel,
                      SearchModeController searchModeController,
                      MajorBodySearchView majorBodySearchView,
                      SmallBodySearchView smallBodySearchView) {
        this.searchViewModel = searchViewModel;
        this.searchViewModel.addListener(this);

        this.setTitle("Celestial Body Search");
        this.setMinimumSize(new Dimension(MINIMUM_WIDTH, MINIMUM_HEIGHT));
        this.setModal(true);
        this.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        this.setLayout(new BorderLayout());
        resultsTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        resultsTable.setFillsViewportHeight(true);
        resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        confirmButton.setEnabled(false);
        resultsTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                confirmButton.setEnabled(hasConfirmableSelection());
            }
        });

        ButtonGroup searchModeGroup = new ButtonGroup();
        searchModeGroup.add(majorToggle);
        searchModeGroup.add(smallToggle);

        majorToggle.addActionListener(evt -> searchModeController.selectMode(SearchState.SearchModes.MAJOR_BODY));
        smallToggle.addActionListener(evt -> searchModeController.selectMode(SearchState.SearchModes.SMALL_BODY));

        JPanel searchModeBar = new JPanel(new GridLayout(1, 2));
        searchModeBar.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        searchModeBar.add(majorToggle);
        searchModeBar.add(smallToggle);

        searchSettingsCard.add(majorBodySearchView, MajorBodySearchViewModel.VIEW_NAME);
        searchSettingsCard.add(smallBodySearchView, SmallBodySearchViewModel.VIEW_NAME);
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.add(searchModeBar, BorderLayout.NORTH);
        searchPanel.add(searchSettingsCard, BorderLayout.CENTER);
        this.add(searchPanel, BorderLayout.NORTH);
        JPanel resultsPanel = new JPanel(new BorderLayout());
        resultsStatus.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        resultsPanel.add(resultsStatus, BorderLayout.NORTH);
        resultsPanel.add(new JScrollPane(resultsTable), BorderLayout.CENTER);
        this.add(resultsPanel, BorderLayout.CENTER);

        JPanel dialogActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        dialogActions.add(cancelButton);
        dialogActions.add(confirmButton);
        this.add(dialogActions, BorderLayout.SOUTH);
        cancelButton.addActionListener(event -> closeWithoutSelection());
        confirmButton.addActionListener(event -> confirmSelectedBody());
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                closeWithoutSelection();
            }
        });
        stateChanged();
        this.pack();
        this.setLocationRelativeTo(null);
    }

    /** Supplies the controller used to hide the dialog without committing a selection. */
    public void setDialogActivationController(DialogActivationController dialogActivationController) {
        this.dialogActivationController = dialogActivationController;
    }

    /** Supplies the controller that commits a selected result to main-view state. */
    public void setBodySelectionController(BodySelectionController bodySelectionController) {
        this.bodySelectionController = bodySelectionController;
    }

    /** Updates the active card, result table, dialog visibility, and confirm availability. */
    @Override
    public void stateChanged() {
        // Because MajorBodySearchView and SmallBodySearchView are both views encapsulated into this view
        // the logic for handling the switching has been put here.
        // I'm not entirely fond of this, might be better to delegate this to a different class?
        // TODO: Review the implementation of this method and refactor as necessary.
        SearchState currentState = searchViewModel.getState();
        String viewName = currentState.getSearchMode() == SearchState.SearchModes.MAJOR_BODY
            ? MajorBodySearchViewModel.VIEW_NAME
            : SmallBodySearchViewModel.VIEW_NAME;
        searchSettingsCardLayout.show(searchSettingsCard, viewName);
        majorToggle.setSelected(currentState.getSearchMode() == SearchState.SearchModes.MAJOR_BODY);
        smallToggle.setSelected(currentState.getSearchMode() == SearchState.SearchModes.SMALL_BODY);
        renderSearchResults(searchViewModel.getSearchOutputData());
        if (this.isVisible() != currentState.getIsDisplayed()) {
            this.setVisible(currentState.getIsDisplayed());
        }
    }

    private void renderSearchResults(SearchOutputData outputData) {
        if (outputData == renderedOutputData) {
            return;
        }
        renderedOutputData = outputData;
        resultsTable.clearSelection();
        confirmButton.setEnabled(false);
        resultsTableModel.setRowCount(0);
        resultsTableModel.setColumnCount(0);
        if (outputData == null) {
            resultsStatus.setText(" ");
            return;
        }

        for (String columnLabel : outputData.getColumnLabels()) {
            resultsTableModel.addColumn(columnLabel);
        }
        for (java.util.List<String> row : outputData.getRows()) {
            resultsTableModel.addRow(row.toArray());
        }
        resizeResultColumns(outputData);
        resultsStatus.setText(outputData.hasResults()
                ? outputData.getRows().size() + " bodies found."
                : "No bodies found.");
    }

    private void resizeResultColumns(SearchOutputData outputData) {
        for (int columnIndex = 0; columnIndex < outputData.getColumnLabels().size(); columnIndex++) {
            int width = getFontMetrics(resultsTable.getFont())
                    .stringWidth(outputData.getColumnLabels().get(columnIndex)) + 24;
            for (java.util.List<String> row : outputData.getRows()) {
                width = Math.max(width, getFontMetrics(resultsTable.getFont())
                        .stringWidth(row.get(columnIndex)) + 24);
            }
            resultsTable.getColumnModel().getColumn(columnIndex).setPreferredWidth(Math.min(width, 420));
        }
    }

    /** Returns whether the selected row contains the required body identity fields. */
    private boolean hasConfirmableSelection() {
        int selectedRow = resultsTable.getSelectedRow();
        if (selectedRow < 0) {
            return false;
        }
        int modelRow = resultsTable.convertRowIndexToModel(selectedRow);
        String id = getCell(modelRow, "ID");
        String name = getCell(modelRow, "Name");
        String designation = getCell(modelRow, "Primary Designation");
        return !id.isBlank() && !(name.isBlank() && designation.isBlank());
    }

    /** Commits the selected row and closes the dialog. */
    private void confirmSelectedBody() {
        if (!hasConfirmableSelection() || bodySelectionController == null) {
            return;
        }
        int modelRow = resultsTable.convertRowIndexToModel(resultsTable.getSelectedRow());
        String id = getCell(modelRow, "ID");
        String name = getCell(modelRow, "Name");
        String nameOrDesignation = name.isBlank() ? getCell(modelRow, "Primary Designation") : name;
        bodySelectionController.confirmSelection(id, nameOrDesignation);
        closeWithoutSelection();
    }

    /** Returns a trimmed table cell value, or an empty string when the column is absent. */
    private String getCell(int modelRow, String columnName) {
        int columnIndex = resultsTableModel.findColumn(columnName);
        if (columnIndex < 0) {
            return "";
        }
        Object value = resultsTableModel.getValueAt(modelRow, columnIndex);
        return value == null ? "" : value.toString().trim();
    }

    /** Hides the dialog without changing the committed body selection. */
    private void closeWithoutSelection() {
        if (dialogActivationController == null) {
            throw new IllegalStateException("DialogActivationController has not been set");
        }
        dialogActivationController.deactivateDialog();
    }
}
