package interface_adapter.body_code_search;

import use_case.body_code_search.SearchOutputBoundary;
import use_case.body_code_search.SearchOutputData;

import javax.swing.SwingUtilities;

/** Adapts use-case search results into state consumed by the Swing search view. */
public class SearchPresenter implements SearchOutputBoundary {
	private final SearchViewModel searchViewModel;

	/** Creates a presenter that updates the given search view model. */
	public SearchPresenter(SearchViewModel searchViewModel) {
		this.searchViewModel = searchViewModel;
	}

	/** Stores results and notifies Swing listeners on the event dispatch thread. */
	@Override
	public void presentSearchResults(SearchOutputData outputData) {
		SwingUtilities.invokeLater(() -> {
			searchViewModel.setSearchOutputData(outputData);
			searchViewModel.notifyStateChanged();
		});
	}
}
