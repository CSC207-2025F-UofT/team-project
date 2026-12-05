package use_case.body_code_search;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Immutable request data for a major-body or filtered small-body search. */
public class SearchInputData {

    /** Supported comparisons for a numeric search filter. */
    public enum ComparisonTypes {
        LESS_THAN, GREATER_THAN, NOT_EQUAL, EQUAL
    }

    /** Orbital characteristics that can be used as small-body search filters. */
    public enum FilterParameter {
        SEMI_MAJOR_AXIS,
        ECCENTRICITY,
        INCLINATION,
        PERIHELION_DISTANCE,
        APHELION_DISTANCE,
        ORBITAL_PERIOD
    }

    /** One parameter, comparison, and numeric value in a search request. */
    public record Filter(FilterParameter parameter, ComparisonTypes comparisonType, float value) {
        public Filter {
            Objects.requireNonNull(parameter, "parameter must not be null");
            Objects.requireNonNull(comparisonType, "comparisonType must not be null");
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException("filter value must be finite");
            } else if ( value < 0 ) {
                throw new IllegalArgumentException("filter value must be non-negative");
            }
        }
    }

    private final boolean isMajorBody;
    private final List<Filter> filters;

    /** Creates the default major-body search request. */
    public SearchInputData() {
        this(new SearchInputDataBuilder(true));
    }

    /** Creates request data from the supplied builder. */
    public SearchInputData(SearchInputDataBuilder builder) {
        Objects.requireNonNull(builder, "builder must not be null");
        this.isMajorBody = builder.isMajorBody;
        this.filters = List.copyOf(builder.filters);
    }

    /** Returns whether the request searches major bodies. */
    public boolean isMajorBody() {
        return isMajorBody;
    }

    /** Returns the immutable filters in the order they were added. */
    public List<Filter> getFilters() {
        return filters;
    }

    /** Incrementally constructs search input data while preserving repeated filters. */
    public static class SearchInputDataBuilder {
        private final boolean isMajorBody;

        private final List<Filter> filters = new ArrayList<>();

        /** Creates a builder for the selected body category. */
        public SearchInputDataBuilder(boolean isMajorBody) {
            this.isMajorBody = isMajorBody;
        }

        /** Appends a filter without replacing earlier filters of the same parameter. */
        public SearchInputDataBuilder addFilter(FilterParameter parameter,
                                                ComparisonTypes comparisonType,
                                                float value) {
            this.filters.add(new Filter(parameter, comparisonType, value));
            return this;
        }

        /** Builds an immutable snapshot of the current request. */
        public SearchInputData build() {
            return new SearchInputData(this);
        }
    }
}