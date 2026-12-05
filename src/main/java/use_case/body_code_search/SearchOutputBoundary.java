package use_case.body_code_search;

/** Output port through which the search use case presents normalized results. */
public interface SearchOutputBoundary {
	/** Sends search results to the presentation layer. */
	void presentSearchResults(SearchOutputData outputData);
}
