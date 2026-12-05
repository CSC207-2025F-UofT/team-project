package use_case.body_code_search;

import java.util.List;
import java.util.Objects;

/** Immutable table data prepared by the search use case for presentation. */
public class SearchOutputData {
	private final List<String> columnLabels;
	private final List<List<String>> rows;

	/** Creates output data with the given column labels and rows. */
	public SearchOutputData(List<String> columnLabels, List<List<String>> rows) {
		Objects.requireNonNull(columnLabels, "columnLabels must not be null");
		Objects.requireNonNull(rows, "rows must not be null");
		this.columnLabels = List.copyOf(columnLabels);
		this.rows = rows.stream().map(List::copyOf).toList();
		if (this.rows.stream().anyMatch(row -> row.size() != this.columnLabels.size())) {
			throw new IllegalArgumentException("each row must match the column count");
		}
	}

	/** Returns the result table's column labels in display order. */
	public List<String> getColumnLabels() {
		return columnLabels;
	}

	/** Returns immutable rows whose values correspond to the column labels. */
	public List<List<String>> getRows() {
		return rows;
	}

	/** Returns whether the search produced at least one body. */
	public boolean hasResults() {
		return !rows.isEmpty();
	}

}
