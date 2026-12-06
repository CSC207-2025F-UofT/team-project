package use_case.body_code_search;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SearchInputDataTest {

    /**
     * Tests to ensure building a filter saves repeated filters in the order they were added.
     */
    @Test
    void testPreservesRepeatedFiltersInInsertionOrder() {
        SearchInputData inputData = new SearchInputData.SearchInputDataBuilder(false)
                .addFilter(SearchInputData.FilterParameter.SEMI_MAJOR_AXIS,
                        SearchInputData.ComparisonTypes.LESS_THAN, 3.5f)
                .addFilter(SearchInputData.FilterParameter.ECCENTRICITY,
                        SearchInputData.ComparisonTypes.GREATER_THAN, 0.2f)
                .addFilter(SearchInputData.FilterParameter.SEMI_MAJOR_AXIS,
                        SearchInputData.ComparisonTypes.NOT_EQUAL, 2.0f)
                .build();

        assertFalse(inputData.isMajorBody());
        assertEquals(List.of(
                new SearchInputData.Filter(SearchInputData.FilterParameter.SEMI_MAJOR_AXIS,
                        SearchInputData.ComparisonTypes.LESS_THAN, 3.5f),
                new SearchInputData.Filter(SearchInputData.FilterParameter.ECCENTRICITY,
                        SearchInputData.ComparisonTypes.GREATER_THAN, 0.2f),
                new SearchInputData.Filter(SearchInputData.FilterParameter.SEMI_MAJOR_AXIS,
                        SearchInputData.ComparisonTypes.NOT_EQUAL, 2.0f)), inputData.getFilters());
    }

    /**
     * Tests to ensure the returned filter from the SearchInputDataBuilder is immutable.
     */
    @Test
    void testReturnedFilterListIsImmutable() {
        SearchInputData inputData = new SearchInputData.SearchInputDataBuilder(false)
                .addFilter(SearchInputData.FilterParameter.INCLINATION,
                        SearchInputData.ComparisonTypes.EQUAL, 5.0f)
                .build();

        assertThrows(UnsupportedOperationException.class, () -> inputData.getFilters().clear());
    }

    /**
     * Tests to ensure the filter rejects non-finite values.
     */
    @Test
    void testFilterRejectsNonFiniteValues() {
        assertThrows(IllegalArgumentException.class, () -> new SearchInputData.Filter(
                SearchInputData.FilterParameter.ORBITAL_PERIOD,
                SearchInputData.ComparisonTypes.EQUAL,
                Float.NaN));
    }

    /**
     * Tests to ensure the filter rejects negative values.
     */
    @Test
    void testFilterRejectsNegativeValues() {
        assertThrows(IllegalArgumentException.class, () -> new SearchInputData.Filter(
                SearchInputData.FilterParameter.ORBITAL_PERIOD,
                SearchInputData.ComparisonTypes.EQUAL,
                -1.0f));
    }
}