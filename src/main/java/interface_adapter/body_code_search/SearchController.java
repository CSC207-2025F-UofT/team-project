package interface_adapter.body_code_search;

import use_case.body_code_search.SearchInputBoundary;
import use_case.body_code_search.SearchInputData;

import java.util.Objects;

/** Adapts small-body search requests from the view to the search input boundary. */
public class SearchController {
	private final SearchInputBoundary searchUseCaseInteractor;

	/** Creates a controller for the search interactor. */
	public SearchController(SearchInputBoundary searchUseCaseInteractor) {
		this.searchUseCaseInteractor = Objects.requireNonNull(
				searchUseCaseInteractor, "searchUseCaseInteractor must not be null");
	}

	/** Submits the provided search request to the use case. */
	public void execute(SearchInputData searchInputData) {
		searchUseCaseInteractor.execute(searchInputData);
	}
}
