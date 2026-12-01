package view;

import interface_adapter.search_tracks.SearchResultRow;
import interface_adapter.search_tracks.SearchResultsState;
import interface_adapter.search_tracks.SearchResultsViewModel;
import interface_adapter.search_tracks.SearchResultsViewModelListener;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;

/**
 * The View that shows the songs found by a search.
 */
public class SearchResultsView extends JPanel implements SearchResultsViewModelListener {

    private static final String[] COLUMNS = {"#", "Title", "Artist", "Album", "Year"};
    private static final int[] COLUMN_WIDTHS = {30, 260, 200, 230, 60};
    private static final int ROW_HEIGHT = 28;

    private final SearchResultsViewModel searchResultsViewModel;

    private final JLabel message;
    private final DefaultTableModel resultsModel;

    public SearchResultsView(SearchResultsViewModel searchResultsViewModel) {

        this.searchResultsViewModel = searchResultsViewModel;
        this.searchResultsViewModel.addListener(this);

        message = new JLabel(" ", SwingConstants.CENTER);

        resultsModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        this.setLayout(new BorderLayout(0, 8));
        this.add(message, BorderLayout.NORTH);
        this.add(new JScrollPane(createResultsTable()), BorderLayout.CENTER);

        stateChanged();
    }

    private JTable createResultsTable() {
        final JTable table = new JTable(resultsModel);
        table.setRowHeight(ROW_HEIGHT);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        final TableColumnModel columns = table.getColumnModel();
        for (int i = 0; i < COLUMN_WIDTHS.length; i++) {
            columns.getColumn(i).setPreferredWidth(COLUMN_WIDTHS[i]);
        }
        return table;
    }

    /**
     * Shows that a search has started. The results replace this when they arrive.
     */
    public void showSearching() {
        message.setText("Searching...");
    }

    @Override
    public void stateChanged() {

        final SearchResultsState state = searchResultsViewModel.getState();

        final String text = state.getMessage();
        // A single space keeps the label's height when there is nothing to say.
        message.setText(text == null || text.isEmpty() ? " " : text);

        resultsModel.setRowCount(0);

        int position = 1;
        for (SearchResultRow row : state.getResults()) {
            resultsModel.addRow(new Object[]{
                    position++,
                    row.getTitle(),
                    row.getArtists(),
                    row.getAlbum(),
                    row.getReleaseYear()
            });
        }
    }
}
