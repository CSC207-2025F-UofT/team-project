package view.search_dialog;

import interface_adapter.body_code_search.SearchController;
import use_case.body_code_search.SearchInputData;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException;

/** View for initiating a major-body search. */
public class MajorBodySearchView extends JPanel {

    private final JButton searchButton = new JButton("Search");
    private final JLabel status = new JLabel(" ");
    private SearchController searchController;

    /** Creates the major-body search card. */
    public MajorBodySearchView() {
        this.setLayout(new FlowLayout());

        JLabel title = new JLabel("Search Major Bodies");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        this.add(title);

        this.add(searchButton);
        this.add(status);
        searchButton.addActionListener(event -> submitSearch());
    }

    /** Supplies the controller used to submit the major-body request. */
    public void setSearchController(SearchController searchController) {
        this.searchController = searchController;
    }

    private void submitSearch() {
        if (searchController == null) {
            throw new IllegalStateException("SearchController has not been set");
        }

        searchButton.setEnabled(false);
        status.setText("Searching...");
        SearchInputData inputData = new SearchInputData();
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                searchController.execute(inputData);
                return null;
            }

            @Override
            protected void done() {
                searchButton.setEnabled(true);
                try {
                    get();
                    status.setText("Search request completed.");
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    status.setText("Search request failed.");
                } catch (ExecutionException exception) {
                    status.setText("Search request failed.");
                }
            }
        }.execute();
    }
}